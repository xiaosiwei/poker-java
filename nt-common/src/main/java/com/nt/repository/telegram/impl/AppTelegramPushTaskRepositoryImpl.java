package com.nt.repository.telegram.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.telegram.TelegramPushTaskStatus;
import com.nt.model.query.TelegramPushTaskQueryParam;
import com.nt.repository.telegram.AppTelegramPushTaskRepository;
import com.nt.repository.telegram.domain.AppTelegramPushTaskDO;
import com.nt.repository.telegram.mapper.AppTelegramPushTaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Repository
@Slf4j
public class AppTelegramPushTaskRepositoryImpl extends ServiceImpl<AppTelegramPushTaskMapper, AppTelegramPushTaskDO> implements AppTelegramPushTaskRepository {

    @Override
    public IPage<AppTelegramPushTaskDO> pageByParam(TelegramPushTaskQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppTelegramPushTaskDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramPushTaskDO::getAdminUserId, param.getAdminUserId());
        wrapper.eq(Objects.nonNull(param.getStatus()), AppTelegramPushTaskDO::getStatus, param.getStatus());
        wrapper.eq(Objects.nonNull(param.getTemplateId()), AppTelegramPushTaskDO::getTemplateId, param.getTemplateId());
        wrapper.like(StringUtils.isNotBlank(param.getTemplateName()), AppTelegramPushTaskDO::getTemplateName, param.getTemplateName());

        IPage<AppTelegramPushTaskDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    @Override
    public List<AppTelegramPushTaskDO> listByParam(TelegramPushTaskQueryParam param) {
        LambdaQueryWrapper<AppTelegramPushTaskDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramPushTaskDO::getAdminUserId, param.getAdminUserId());
        wrapper.eq(Objects.nonNull(param.getStatus()), AppTelegramPushTaskDO::getStatus, param.getStatus());
        wrapper.eq(Objects.nonNull(param.getTemplateId()), AppTelegramPushTaskDO::getTemplateId, param.getTemplateId());

        return list(wrapper);
    }

    @Override
    public Boolean removeByTemplateId(Long templateId) {
        LambdaQueryWrapper<AppTelegramPushTaskDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramPushTaskDO::getTemplateId, templateId);

        return remove(wrapper);
    }

    @Override
    public List<AppTelegramPushTaskDO> listWaiting() {
        LambdaQueryWrapper<AppTelegramPushTaskDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramPushTaskDO::getStatus, TelegramPushTaskStatus.WAITING.getCode());
        wrapper.ge(AppTelegramPushTaskDO::getTaskTime, LocalDateTime.now());

        return list(wrapper);
    }

    @Override
    public Boolean updateStatus(Long id, Integer status) {
        AppTelegramPushTaskDO updateDO = new AppTelegramPushTaskDO();
        updateDO.setId(id);
        updateDO.setStatus(status);
        return updateById(updateDO);
    }
}
