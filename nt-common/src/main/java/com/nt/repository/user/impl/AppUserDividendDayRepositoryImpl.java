package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.DividendLogStatus;
import com.nt.common.enums.UserTypeEnum;
import com.nt.repository.user.AppUserDividendDayRepository;
import com.nt.repository.user.domain.AppUserDividendDayDO;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.repository.user.mapper.AppUserDividendDayMapper;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
@Slf4j
public class AppUserDividendDayRepositoryImpl extends ServiceImpl<AppUserDividendDayMapper, AppUserDividendDayDO> implements AppUserDividendDayRepository {

    @Override
    public boolean addAmount(LocalDate day, Long adminUserId, Long userId, Integer userType,
                             Integer walletType, BigDecimal amount) {
        AppUserDividendDayDO dividendDayDO = this.getByDay(day, userId);
        if (null == dividendDayDO) {
            dividendDayDO = new AppUserDividendDayDO();
            dividendDayDO.setDividendDay(day);
            dividendDayDO.setUserType(userType);
            dividendDayDO.setAmount(amount);
            dividendDayDO.setAdminUserId(adminUserId);
            dividendDayDO.setUserId(userId);
            dividendDayDO.setWalletType(walletType);
            //状态：代理类型无需结算，直接DONE
            dividendDayDO.setStatus(UserTypeEnum.AGENT.equalByCode(userType)
                    ? DividendLogStatus.DONE.code() : DividendLogStatus.INIT.getCode());
            return this.save(dividendDayDO);
        } else {
            return baseMapper.addAmount(dividendDayDO.getId(), amount) > 0;
        }
    }

    @Override
    public AppUserDividendDayDO getByDay(LocalDate day, Long userId) {
        LambdaQueryWrapper<AppUserDividendDayDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDividendDayDO::getUserId, userId);
        wrapper.eq(AppUserDividendDayDO::getDividendDay, day);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public List<AppUserDividendDayDO> listByStatus(Integer userType, Integer status, LocalDate maxDay, int limit) {
        LambdaQueryWrapper<AppUserDividendDayDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserDividendDayDO::getUserType, userType);
        wrapper.lt(AppUserDividendDayDO::getDividendDay, maxDay);
        wrapper.lt(AppUserDividendDayDO::getStatus, status);
        wrapper.last("LIMIT " + limit);
        return list(wrapper);
    }
}
