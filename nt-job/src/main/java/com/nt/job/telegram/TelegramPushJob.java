package com.nt.job.telegram;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Maps;
import com.nt.common.enums.telegram.TelegramPushTaskStatus;
import com.nt.common.enums.telegram.TelegramTextEnum;
import com.nt.components.TelegramSenderCommon;
import com.nt.repository.telegram.AppTelegramBotRepository;
import com.nt.repository.telegram.AppTelegramConfigRepository;
import com.nt.repository.telegram.AppTelegramPushTaskRepository;
import com.nt.repository.telegram.AppTelegramPushTemplateRepository;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
import com.nt.repository.telegram.domain.AppTelegramPushTaskDO;
import com.nt.repository.telegram.domain.AppTelegramPushTemplateDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.webapp.WebAppInfo;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@Slf4j
@ConditionalOnProperty(name = "cds.schedule.enable", havingValue = "true")
public class TelegramPushJob {
    @Resource
    private AppTelegramPushTaskRepository taskRepository;
    @Resource
    private AppTelegramPushTemplateRepository templateRepository;
    @Resource
    private AppTelegramBotRepository telegramBotRepository;
    @Resource
    private AppTelegramConfigRepository appTelegramConfigRepository;
    @Value("${newtoken.app.url}")
    private String APP_URL;

    /**
     * 5秒跑一次
     */
    @Scheduled(fixedDelay = 60, initialDelay = 8, timeUnit = TimeUnit.SECONDS)
    public void doJob() {
        List<AppTelegramPushTaskDO> taskDOS = taskRepository.listWaiting();
        if (CollectionUtils.isEmpty(taskDOS)) {
            return;
        }
        log.info("nt job log start -> class={}", this.getClass().getSimpleName());
        Map<Long, TelegramSenderCommon> senderMap = buildSenderMap(taskDOS);
        for (AppTelegramPushTaskDO taskDO : taskDOS) {
            // 如果模板关闭，则不推送
            AppTelegramPushTemplateDO templateDO = templateRepository.getById(taskDO.getTemplateId());
            if (templateDO.getStatus() == 0) {
                continue;
            }
            log.info("[TelegramPushJob] Start! TaskId:{}", taskDO.getId());
            // 先更新为进行中，防止重入
            taskRepository.updateStatus(taskDO.getId(), TelegramPushTaskStatus.PUSHING.getCode());

            // 获取admin telegramBot
            TelegramSenderCommon sender = senderMap.get(taskDO.getAdminUserId());

            // 更新触达人数，并更新为已完成
            Long touchUserCount = doTask(taskDO, templateDO, sender);
            AppTelegramPushTaskDO updateTaskDO = new AppTelegramPushTaskDO();
            updateTaskDO.setId(taskDO.getId());
            updateTaskDO.setTouchUserCount(touchUserCount);
            updateTaskDO.setStatus(TelegramPushTaskStatus.FINISH.getCode());
            taskRepository.updateById(updateTaskDO);
            log.info("[TelegramPushJob] Finish! TaskId:{}", taskDO.getId());
        }
        log.info("nt job log end -> class={}", this.getClass().getSimpleName());

    }

    private Long doTask(AppTelegramPushTaskDO taskDO, AppTelegramPushTemplateDO templateDO, TelegramSenderCommon sender) {
        Integer pageSize = 200;
        Long touchUserCount = 0L;

        // 每次捞出一页出来发送
        for (Integer page = 0; ; page++) {
            IPage<AppTelegramConfigDO> telegramConfigDOIPage =
                    appTelegramConfigRepository.pageByAdminUserId(taskDO.getAdminUserId(), page, pageSize);
            if (CollectionUtils.isEmpty(telegramConfigDOIPage.getRecords())) {
                break;
            }

            for (AppTelegramConfigDO telegramConfigDO : telegramConfigDOIPage.getRecords()) {
                try {
                    doSend(telegramConfigDO, templateDO, sender);
                } catch (Exception e) {
                    log.error("TelegramPushJob kiss error.", e);
                }
            }
            touchUserCount++;
        }

        return touchUserCount;
    }

    private void doSend(AppTelegramConfigDO telegramConfigDO, AppTelegramPushTemplateDO templateDO, TelegramSenderCommon sender) throws TelegramApiException {
        if (StringUtils.isBlank(telegramConfigDO.getTelegramChatId())) {
            return;
        }

        Integer language = telegramConfigDO.getLanguage();

        Map<String, String> row = Maps.newLinkedHashMap();
        row.put(TelegramTextEnum.BEGIN_APP.getText(language), String.format(APP_URL, sender.getUsername()));
        SendPhoto sendPhoto =  SendPhoto.builder().caption(templateDO.getText()).parseMode("HTML")
                .replyMarkup(buildUrlKeyboard(row))
                .chatId(telegramConfigDO.getTelegramChatId())
                .photo(new InputFile(templateDO.getPhotoUrl()))
                .build();
        log.info("build start message，the content is:{}", JSON.toJSONString(sendPhoto));

        sender.execute(sendPhoto);
    }


    private Map<Long, TelegramSenderCommon> buildSenderMap(List<AppTelegramPushTaskDO> taskDOS ) {
        // 获得所有的bot配置，并构造senderMap
        List<Long> adminUserIds = taskDOS.stream().map(AppTelegramPushTaskDO::getAdminUserId).distinct().collect(Collectors.toList());
        Map<Long, AppTelegramBotDO> botDOMap = telegramBotRepository.mapByAdminUserIds(adminUserIds);
        Map<Long, TelegramSenderCommon> result = Maps.newHashMap();
        for (AppTelegramBotDO botDO : botDOMap.values()) {
            result.put(botDO.getAdminUserId(), new TelegramSenderCommon(botDO.getToken(), botDO.getUsername()));
        }
        return result;
    }

    public static InlineKeyboardMarkup buildUrlKeyboard(Map<String, String>... buttonInfos) {
        InlineKeyboardMarkup markupInline = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rowsInline = new ArrayList<>();
        for (Map<String, String> buttonInfo : buttonInfos) {
            List<InlineKeyboardButton> row = new ArrayList<>();
            buttonInfo.forEach((k, v) -> row.add(InlineKeyboardButton.builder()
                    .text(k)
                    .webApp(WebAppInfo.builder().url(v).build()).build()));
            rowsInline.add(row);
        }
        markupInline.setKeyboard(rowsInline);
        return markupInline;
    }
}
