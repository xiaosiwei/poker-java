package com.nt.service;

import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.user.domain.AppUserDividendConfDO;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/27
 **/
public interface AppUserDividendConfService {

    AppUserDividendConfDO getByUserId(Long userId);

    List<AppUserDividendConfDO> getByUserIds(List<Long> userIds);

    void create(AppUserDO userDO, BigDecimal dividendRate);

}
