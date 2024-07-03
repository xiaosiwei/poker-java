package com.nt.repository.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.UserTypeEnum;
import com.nt.model.query.AdminUserQueryParam;
import com.nt.repository.admin.domain.AdminUserDO;


import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface AdminUserRepository extends IService<AdminUserDO> {

    AdminUserDO getByAppUserId(Long appUserId);

    AdminUserDO getByUserName(String userName);

    List<AdminUserDO> listOnlineAgent();

    Map<Long, AdminUserDO> mapByIds(List<Long> adminUserIds);

    boolean updateStatus(Long id,Integer oldStatus,Integer newStatus);

    boolean updateAdminUserPassword(AdminUserQueryParam param);

    boolean updateAgent(Long id, String name, Long telegramUserId,BigDecimal dividendRate);

    IPage<AdminUserDO> pageByParam(AdminUserQueryParam param, Integer page, Integer pageSize);
}
