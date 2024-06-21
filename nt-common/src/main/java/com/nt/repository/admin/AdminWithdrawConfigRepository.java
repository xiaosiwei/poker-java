package com.nt.repository.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.admin.domain.AdminWithdrawConfigDO;

import java.util.List;
import java.util.Map;

public interface AdminWithdrawConfigRepository extends IService<AdminWithdrawConfigDO> {

    AdminWithdrawConfigDO getOneByAdminUserId(Long adminUserId);
}
