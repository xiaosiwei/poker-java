package com.nt.repository.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;

public interface AdminSubUserRepository extends IService<AdminSubUserDO> {

    AdminSubUserDO getByUserName(String userName);
}
