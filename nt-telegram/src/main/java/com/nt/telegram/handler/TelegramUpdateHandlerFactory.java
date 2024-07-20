package com.nt.telegram.handler;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.telegram.TelegramBotStatusEnum;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.service.AppTelegramBotService;
import com.nt.telegram.TelegramUtil;
import com.nt.telegram.context.BotContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Component
@Slf4j
public class TelegramUpdateHandlerFactory implements InitializingBean {

    @Resource
    private AppTelegramBotService telegramBotService;

    @Resource
    private RedisLock redisLock;

    @Resource
    private CommandProcessor commandProcessor;

    private static final Map<Long, ExecutorService> executorServiceMap = new ConcurrentHashMap<>();


    public void doUpdate(String username, String callbackKey, Update update) {
        AppTelegramBotDO telegramBotDO = telegramBotService.getByCallbackKey(callbackKey);
        if (null == telegramBotDO || !TelegramBotStatusEnum.ENABLE.code().equals(telegramBotDO.getStatus())) {
            log.warn("this bot is not exist or has been forbidden，username={}, callbackKey={}, update={}", username, callbackKey, JSON.toJSONString(update));
            return;
        }
        this.doUpdate(telegramBotDO, update);
    }

    private void doUpdate(AppTelegramBotDO telegramBotDO, Update update) {
        ExecutorService executorService = getExecutor(telegramBotDO);
        executorService.execute(() -> {
            String chatId = TelegramUtil.getChatId(update);
            try(AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.TELEGRAM_CHAT_ID, chatId,
                    5, 10)) {
                if (!lock.getSuccess()) {
                    return;
                }
                BotContext.bind(telegramBotDO);
                commandProcessor.process(update);
            } catch (Throwable t) {
                log.error("unknow exception", t);
            } finally {
                BotContext.remove();
            }
        });

    }

    private ExecutorService getExecutor(AppTelegramBotDO telegramBotDO) {
        ExecutorService executorService = executorServiceMap.get(telegramBotDO.getId());
        if (null == executorService) {
            synchronized (this) {
                executorService = executorServiceMap.get(telegramBotDO.getId());
                if (null == executorService) {
                    executorService = new ThreadPoolExecutor(telegramBotDO.getThreadNum(), telegramBotDO.getThreadNum(),
                            30L, TimeUnit.SECONDS, new LinkedBlockingDeque<>(128));
                    executorServiceMap.put(telegramBotDO.getId(), executorService);
                }
            }
        }
        return executorService;
    }


    @Override
    public void afterPropertiesSet() throws Exception {

        List<AppTelegramBotDO> botList = telegramBotService.listAllByStatus(TelegramBotStatusEnum.ENABLE);

        if (CollectionUtils.isEmpty(botList)) {
            return;
        }

        for (AppTelegramBotDO telegramBotDO : botList) {
            executorServiceMap.put(telegramBotDO.getId(),
                    new ThreadPoolExecutor(telegramBotDO.getThreadNum(), telegramBotDO.getThreadNum(),
                            30L, TimeUnit.SECONDS, new LinkedBlockingDeque<>(128)));
        }
    }
}
