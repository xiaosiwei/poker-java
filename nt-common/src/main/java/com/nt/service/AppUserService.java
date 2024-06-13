package com.nt.service;

import com.nt.common.enums.UserTypeEnum;
import com.nt.repository.user.domain.AppUserDO;

import java.util.List;
import java.util.Map;

public interface AppUserService {

    AppUserDO getById(Long userId);

    AppUserDO createUser(Long adminUserId, Long referUserId, Long telegramUserId, String name);

    AppUserDO createAdminUser(Long adminUserId, UserTypeEnum userType, Long telegramUserId, String name);

    AppUserDO getByReferCode(String referCode);

    void updateById(AppUserDO update);

    List<String> existAddr(List<String> addrList);

    List<AppUserDO> listByIds(List<Long> ids);

    Map<Long, AppUserDO> mapByIds(List<Long> ids);

}
