package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.DividendLogStatus;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.user.domain.AppUserDividendDayDO;
import com.nt.repository.user.domain.AppUserDividendLogDO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AppUserDividendDayRepository extends IService<AppUserDividendDayDO> {

    boolean addAmount(LocalDate day, Long adminUserId, Long userId, Integer userType,
                      Integer walletType, BigDecimal amount);
    AppUserDividendDayDO getByDay(LocalDate day, Long userId);

    List<AppUserDividendDayDO> listByStatus(Integer userType, Integer status, LocalDate maxDay, int limit);

    BigDecimal calcTotalAmount(Long adminUserId, Long userId, UserTypeEnum userType, WalletTypeEnum walletType, LocalDate day);
}
