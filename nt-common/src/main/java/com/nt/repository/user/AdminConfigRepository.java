package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.user.domain.AdminConfigDO;

public interface AdminConfigRepository extends IService<AdminConfigDO> {


    AdminConfigDO getByAdminUserId(Long adminUserId, String key);

}
