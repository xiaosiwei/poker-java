package com.nt.repository.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.admin.domain.AdminChargeConfigDO;

public interface AdminChargeConfigRepository extends IService<AdminChargeConfigDO> {

    AdminChargeConfigDO getOneByAdminUserId(Long adminUserId);
}
