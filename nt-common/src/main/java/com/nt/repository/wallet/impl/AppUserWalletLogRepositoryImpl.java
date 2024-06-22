package com.nt.repository.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.model.query.AppUserWalletLogQueryParam;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.user.domain.AppUserDividendDayDO;
import com.nt.repository.wallet.AppUserWalletLogRepository;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;
import com.nt.repository.wallet.mapper.AppUserWalletLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;


@Repository
@Slf4j
public class AppUserWalletLogRepositoryImpl extends ServiceImpl<AppUserWalletLogMapper, AppUserWalletLogDO> implements AppUserWalletLogRepository {

    @Override
    public void saveLog(Long walletId, Long adminUserId, Long userId, WalletTypeEnum walletType, WalletBizTypeEnum bizType, String bizId,
                        BigDecimal before, BigDecimal amount, BigDecimal after, String remark) {
        AppUserWalletLogDO logDO = AppUserWalletLogDO.builder()
                .walletId(walletId)
                .userId(userId)
                .bizId(bizId)
                .walletType(walletType.code())
                .bizType(bizType.getCode())
                .opType(bizType.getOpType().code())
                .opAmount(amount)
                .beforeAmount(before)
                .afterAmount(after)
                .remark(remark)
                .build();
        logDO.setAdminUserId(adminUserId);
        logDO.setCreateTime(LocalDateTime.now());
        logDO.setUpdateTime(LocalDateTime.now());
        this.save(logDO);
    }

    @Override
    public AppUserWalletLogDO getByOpTypeAndBizId(WalletBizTypeEnum opType, WalletTypeEnum walletType, String bizId) {
        LambdaQueryWrapper<AppUserWalletLogDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserWalletLogDO::getOpType, opType.getCode());
        wrapper.eq(AppUserWalletLogDO::getBizId, bizId);
        wrapper.eq(AppUserWalletLogDO::getWalletType, walletType.code());
        return getOne(wrapper);
    }

    @Override
    public List<AppUserWalletLogDO> listWalletLog(Long userId, Integer walletType, Integer walletBizType, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppUserWalletLogDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserWalletLogDO::getUserId, userId);
        wrapper.orderByDesc(AppUserWalletLogDO::getId);
        if (null != walletBizType) {
            wrapper.eq(AppUserWalletLogDO::getBizType, walletBizType);
        }
        if (null != walletType) {
            wrapper.eq(AppUserWalletLogDO::getWalletType, walletType);
        }
        wrapper.ge(AppUserWalletLogDO::getCreateTime, LocalDateTime.now().minusDays(3)); //仅支持查询最近3天的数据
        wrapper.last("LIMIT " + pageSize);
        return this.list(wrapper);
    }

    @Override
    public AppUserWalletLogDO getLog(Integer walletType, Integer bizType, String bizId) {
        LambdaQueryWrapper<AppUserWalletLogDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppUserWalletLogDO::getWalletType, walletType);
        wrapper.eq(AppUserWalletLogDO::getBizType, bizType);
        wrapper.eq(AppUserWalletLogDO::getBizId, bizId);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public BigDecimal sumLogAmount(List<Long> userIds, WalletBizTypeEnum bizType) {
        QueryWrapper<AppUserWalletLogDO> wrapper = new QueryWrapper<>();
        wrapper.select("sum(op_amount) as s ");
        LambdaQueryWrapper<AppUserWalletLogDO> lambdaQueryWrapper = wrapper.lambda();
        lambdaQueryWrapper.in(AppUserWalletLogDO::getUserId, userIds)
                .eq(AppUserWalletLogDO::getBizType, bizType);
        Map<String, Object> map = getMap(lambdaQueryWrapper);

        if (MapUtils.isEmpty(map)) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(Double.valueOf(map.get("s").toString()));
    }

    @Override
    public BigDecimal sumLogAmount(Long adminUserId, WalletBizTypeEnum bizType, Long userId,
                                   LocalDateTime start, LocalDateTime end) {
        QueryWrapper<AppUserWalletLogDO> wrapper = new QueryWrapper<>();
        wrapper.select("sum(amount) as s ");
        LambdaQueryWrapper<AppUserWalletLogDO> lambdaQueryWrapper = wrapper.lambda();
        lambdaQueryWrapper.eq(AppUserWalletLogDO::getAdminUserId, adminUserId);
        if (Objects.nonNull(bizType)) {
            lambdaQueryWrapper.eq(AppUserWalletLogDO::getBizType, bizType.getCode());
        }
        if (Objects.nonNull(userId)) {
            lambdaQueryWrapper.eq(AppUserWalletLogDO::getUserId, userId);
        }

        if (Objects.nonNull(start)) {
            lambdaQueryWrapper.ge(AppUserWalletLogDO::getCreateTime, start);
        }

        if (Objects.nonNull(end)) {
            lambdaQueryWrapper.lt(AppUserWalletLogDO::getCreateTime, end);
        }

        Map<String, Object> map = getMap(lambdaQueryWrapper);

        if (MapUtils.isEmpty(map)) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(Double.valueOf(map.get("s").toString()));
    }

    @Override
    public IPage<AppUserWalletLogDO> pageByParam(AppUserWalletLogQueryParam logQueryParam, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppUserWalletLogDO> wrapper = buildQueryWrapperByParam(logQueryParam);
        IPage<AppUserWalletLogDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    private LambdaQueryWrapper<AppUserWalletLogDO> buildQueryWrapperByParam(AppUserWalletLogQueryParam param) {
        LambdaQueryWrapper<AppUserWalletLogDO> wrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(param.getAdminUserId())) {
            wrapper.eq(AppUserWalletLogDO::getAdminUserId, param.getAdminUserId());
        }
        if (Objects.nonNull(param.getUserId())) {
            wrapper.eq(AppUserWalletLogDO::getUserId, param.getUserId());
        }
        if (Objects.nonNull(param.getWalletType())) {
            wrapper.eq(AppUserWalletLogDO::getWalletType, param.getWalletType());
        }
        if (Objects.nonNull(param.getBizType())) {
            wrapper.eq(AppUserWalletLogDO::getBizType, param.getBizType());
        }
        if (Objects.nonNull(param.getStartCreateTime())) {
            wrapper.ge(AppUserWalletLogDO::getCreateTime, param.getStartCreateTime());
        }
        if (Objects.nonNull(param.getEndCreateTime())) {
            wrapper.le(AppUserWalletLogDO::getCreateTime, param.getEndCreateTime());
        }
        return wrapper;
    }
}
