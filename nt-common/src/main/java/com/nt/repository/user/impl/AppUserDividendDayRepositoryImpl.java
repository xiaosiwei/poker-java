package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.DividendLogStatus;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.user.AppUserDividendDayRepository;
import com.nt.repository.user.domain.AppUserDividendDayDO;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.repository.user.mapper.AppUserDividendDayMapper;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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

    @Override
    public BigDecimal calcTotalAmount(Long adminUserId, Long userId, UserTypeEnum userType, WalletTypeEnum walletType, LocalDate day) {
        QueryWrapper<AppUserDividendDayDO> wrapper = new QueryWrapper<>();
        wrapper.select("sum(amount) as s ");
        LambdaQueryWrapper<AppUserDividendDayDO> lambdaQueryWrapper = wrapper.lambda();
        lambdaQueryWrapper.eq(AppUserDividendDayDO::getAdminUserId, adminUserId)
                .eq(AppUserDividendDayDO::getUserType, userType.getCode());
        if (Objects.nonNull(userId)) {
            lambdaQueryWrapper.eq(AppUserDividendDayDO::getUserId, userId);
        }
        if (Objects.nonNull(walletType)) {
            lambdaQueryWrapper.eq(AppUserDividendDayDO::getWalletType, walletType.getCode());
        }
        if (Objects.nonNull(day)) {
            lambdaQueryWrapper.eq(AppUserDividendDayDO::getDividendDay, day);
        }

        Map<String, Object> map = getMap(lambdaQueryWrapper);

        if (MapUtils.isEmpty(map)) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(Double.valueOf(map.get("s").toString()));
    }
}
