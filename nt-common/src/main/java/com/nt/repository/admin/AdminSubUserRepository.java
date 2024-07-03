package com.nt.repository.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.UserTypeEnum;
import com.nt.model.query.AdminSubUserQueryParam;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;

public interface AdminSubUserRepository extends IService<AdminSubUserDO> {

    AdminSubUserDO getByUserName(String userName);

    boolean updateStatus(Long id,Integer oldStatus,Integer newStatus);

    boolean updateAdminSubUserPassword(Long id,String salt,String password);

    boolean  updateOperator(Long id,String name);

    IPage<AdminSubUserDO> pageByParam(AdminSubUserQueryParam queryParam, Integer page, Integer pageSize);
}
