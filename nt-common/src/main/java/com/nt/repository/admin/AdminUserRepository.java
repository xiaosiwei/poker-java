package com.nt.repository.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.game.domain.GameDO;

public interface AdminUserRepository extends IService<AdminUserDO> {

    AdminUserDO getByAppUserId(Long appUserId);

    AdminUserDO getByUserName(String userName);
}
