package com.nt.repository.telegram.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.model.query.TelegramPushTemplateQueryParam;
import com.nt.repository.telegram.AppTelegramPushTemplateRepository;
import com.nt.repository.telegram.domain.AppTelegramPushTemplateDO;
import com.nt.repository.telegram.mapper.AppTelegramPushTemplateMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class AppTelegramPushTemplateRepositoryImpl extends ServiceImpl<AppTelegramPushTemplateMapper, AppTelegramPushTemplateDO> implements AppTelegramPushTemplateRepository {

    @Override
    public IPage<AppTelegramPushTemplateDO> pageByParam(TelegramPushTemplateQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppTelegramPushTemplateDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppTelegramPushTemplateDO::getAdminUserId, param.getAdminUserId());
        wrapper.eq(Objects.nonNull(param.getStatus()), AppTelegramPushTemplateDO::getStatus, param.getStatus());

        IPage<AppTelegramPushTemplateDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    @Override
    public Map<Long, AppTelegramPushTemplateDO> mapByIds(List<Long> ids) {
        LambdaQueryWrapper<AppTelegramPushTemplateDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AppTelegramPushTemplateDO::getId, ids);
        List<AppTelegramPushTemplateDO> templateDOS = list(wrapper);

        return templateDOS.stream().collect(Collectors.toMap(AppTelegramPushTemplateDO::getId, Function.identity()));
    }
}
