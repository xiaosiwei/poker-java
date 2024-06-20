package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.user.domain.AppUserDO;

import java.time.LocalDateTime;
import java.util.List;

public interface AppUserRepository extends IService<AppUserDO> {
    AppUserDO getByReferCode(String referCode);

    List<Long> listIdByType(Integer code, int offset, int limit);

    Long countByReferUserIds(List<Long> userIds);

    List<String> existAddr(List<String> addrList);

    Long countByAdminUserIdAndCreateTime(Long adminUserId, LocalDateTime start, LocalDateTime end);

    AppUserDO getByTelegramId(Long telegramUserId);
}
