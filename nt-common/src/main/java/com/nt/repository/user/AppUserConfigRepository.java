package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.UserConfigType;
import com.nt.repository.user.domain.AppUserConfigDO;

import java.math.BigDecimal;

public interface AppUserConfigRepository extends IService<AppUserConfigDO> {


    AppUserConfigDO getByUserId(Long userId, String key);

}
