package com.nt.repository.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.UserTypeEnum;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;

public interface AdminSubUserRepository extends IService<AdminSubUserDO> {

    AdminSubUserDO getByUserName(String userName);
    IPage<AdminSubUserDO> pageByParam(UserTypeEnum userType, String userName, String name, Integer page, Integer pageSize);
}
