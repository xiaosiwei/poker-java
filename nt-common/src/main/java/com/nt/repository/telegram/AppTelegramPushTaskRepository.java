package com.nt.repository.telegram;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.query.TelegramPushTaskQueryParam;
import com.nt.repository.telegram.domain.AppTelegramPushTaskDO;

import java.util.List;

public interface AppTelegramPushTaskRepository extends IService<AppTelegramPushTaskDO> {
    IPage<AppTelegramPushTaskDO> pageByParam(TelegramPushTaskQueryParam param, Integer page, Integer pageSize);

    List<AppTelegramPushTaskDO> listByParam(TelegramPushTaskQueryParam param);

    Boolean removeByTemplateId(Long templateId);

    List<AppTelegramPushTaskDO> listWaiting();

    Boolean updateStatus(Long id, Integer status);
}
