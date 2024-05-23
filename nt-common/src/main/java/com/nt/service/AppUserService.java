package com.nt.service;

import com.nt.repository.user.domain.AppUserDO;

import java.util.List;

public interface AppUserService {

    AppUserDO getById(Long userId);

    AppUserDO createUser(Long referUserId, Long telegramUserId, String name);

    AppUserDO getByReferCode(String referCode);

    void updateById(AppUserDO update);

    List<String> existAddr(List<String> addrList);

}
