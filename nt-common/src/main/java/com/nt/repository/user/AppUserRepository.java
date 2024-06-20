package com.nt.repository.user;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.query.AppUserQueryParam;
import com.nt.model.req.admin.AdminMemberBalanceListRequestVO;
import com.nt.repository.user.domain.AppUserDO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface AppUserRepository extends IService<AppUserDO> {
    AppUserDO getByReferCode(String referCode);

    List<Long> listIdByType(Integer code, int offset, int limit);

    Long countByReferUserIds(List<Long> userIds);

    List<String> existAddr(List<String> addrList);

    Long countByAdminUserIdAndCreateTime(Long adminUserId, LocalDateTime start, LocalDateTime end);

    AppUserDO getByTelegramId(Long telegramUserId);

    IPage<AppUserDO> pageByParam(AppUserQueryParam param, Integer page, Integer pageSize);

    Map<Long, AppUserDO> mapByIds(List<Long> userIds);

    AppUserDO getOneByParam(AppUserQueryParam userQueryParam);
}
