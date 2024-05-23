package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.user.domain.AppConfigDO;

public interface AppConfigRepository extends IService<AppConfigDO> {
    AppConfigDO getByParamKey(String paramKey);
}
