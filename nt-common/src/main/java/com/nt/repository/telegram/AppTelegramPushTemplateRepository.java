package com.nt.repository.telegram;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.query.TelegramPushTemplateQueryParam;
import com.nt.repository.telegram.domain.AppTelegramPushTemplateDO;

import java.util.List;
import java.util.Map;

public interface AppTelegramPushTemplateRepository extends IService<AppTelegramPushTemplateDO> {
    IPage<AppTelegramPushTemplateDO> pageByParam(TelegramPushTemplateQueryParam queryParam, Integer page, Integer pageSize);

    Map<Long, AppTelegramPushTemplateDO> mapByIds(List<Long> ids);
}
