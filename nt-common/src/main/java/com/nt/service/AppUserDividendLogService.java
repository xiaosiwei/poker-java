package com.nt.service;

import com.nt.common.enums.DividendLogStatus;
import com.nt.repository.user.domain.AppUserDividendLogDO;

import java.util.Collection;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/27
 **/
public interface AppUserDividendLogService {

    void saveBatch(List<AppUserDividendLogDO> dividendLogList);

    List<AppUserDividendLogDO> listByStatus(DividendLogStatus status, int limit);

    void updateById(AppUserDividendLogDO updateLog);

    List<AppUserDividendLogDO> listByBizId(Integer code, String bizId, Long userId);
}
