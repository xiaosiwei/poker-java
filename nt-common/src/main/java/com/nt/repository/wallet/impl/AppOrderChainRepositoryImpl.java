package com.nt.repository.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.OrderChainStatusEnum;
import com.nt.model.bo.OrderChainBO;
import com.nt.model.query.AppOrderChainQueryParam;
import com.nt.repository.wallet.AppOrderChainRepository;
import com.nt.repository.wallet.domain.AppOrderChainDO;
import com.nt.repository.wallet.domain.AppUserWalletLogDO;
import com.nt.repository.wallet.mapper.AppOrderChainMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Repository
@Slf4j
public class AppOrderChainRepositoryImpl extends ServiceImpl<AppOrderChainMapper, AppOrderChainDO> implements AppOrderChainRepository {

    @Override
    public AppOrderChainDO getByOrderNo(Long orderNo) {
        LambdaQueryWrapper<AppOrderChainDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppOrderChainDO::getOrderNo, orderNo);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public boolean updateStatusById(Long id, String transHash, Integer oldStatus, Integer newStatus, String remark) {
        LambdaQueryWrapper<AppOrderChainDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppOrderChainDO::getId, id);
        wrapper.eq(AppOrderChainDO::getStatus, oldStatus);
        AppOrderChainDO update = new AppOrderChainDO();
        update.setStatus(newStatus);
        update.setUpdateTime(LocalDateTime.now());
        if (StringUtils.isNotBlank(remark)) {
            update.setRemark(remark);
        }

        if (StringUtils.isNotBlank(transHash)) {
            update.setTransHash(transHash);
        }
        return this.update(update, wrapper);
    }

    @Override
    public List<OrderChainBO> getMinProcessingId() {
        return baseMapper.getMinProcessingId();
    }

    @Override
    public int countProcessingByQueueId(Long queueId) {
        LambdaQueryWrapper<AppOrderChainDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppOrderChainDO::getQueueId, queueId);
        wrapper.in(AppOrderChainDO::getStatus, Arrays.asList(OrderChainStatusEnum.WAIT_SUBMIT.getCode(),
                OrderChainStatusEnum.WAIT_CONFIRM.getCode()));
        return (int) this.count(wrapper);
    }

    @Override
    public List<AppOrderChainDO> listByToAddrAndType(String toAddr, Integer type, Integer status, Integer limit) {
        LambdaQueryWrapper<AppOrderChainDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppOrderChainDO::getToAddr, toAddr);
        wrapper.eq(AppOrderChainDO::getOrderType, type);
        if (null != status) {
            wrapper.eq(AppOrderChainDO::getStatus, status);
        }
        wrapper.orderByDesc(AppOrderChainDO::getId);
        wrapper.last("LIMIT " + limit);
        return list(wrapper);

    }

    @Override
    public List<AppOrderChainDO> listByUserIdAndType(Long userId, Integer type, Integer status, Integer limit) {
        LambdaQueryWrapper<AppOrderChainDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppOrderChainDO::getUserId, userId);
        wrapper.eq(AppOrderChainDO::getOrderType, type);
        if (null != status) {
            wrapper.eq(AppOrderChainDO::getStatus, status);
        }
        wrapper.ge(AppOrderChainDO::getCreateTime, LocalDateTime.now().minusDays(3)); //只查询最近三天的数据
        wrapper.orderByDesc(AppOrderChainDO::getId);
        wrapper.last("LIMIT " + limit);
        return list(wrapper);
    }

    @Override
    public IPage<AppOrderChainDO> pageByParam(AppOrderChainQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppOrderChainDO> wrapper = buildWrapperByParam(param);
        IPage<AppOrderChainDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    @Override
    public Long countByUserId(Long userId, Integer orderType, LocalDateTime minCreateTime, LocalDateTime maxCreateTime, Integer status) {
        LambdaQueryWrapper<AppOrderChainDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppOrderChainDO::getUserId, userId);
        if (null != orderType) {
            wrapper.eq(AppOrderChainDO::getOrderType, orderType);
        }
        if (null != minCreateTime) {
            wrapper.ge(AppOrderChainDO::getCreateTime, minCreateTime);
        }
        if (null != maxCreateTime) {
            wrapper.le(AppOrderChainDO::getCreateTime, maxCreateTime);
        }
        if (null != status) {
            wrapper.eq(AppOrderChainDO::getStatus, status);
        }
        return count(wrapper);
    }

    private LambdaQueryWrapper<AppOrderChainDO> buildWrapperByParam(AppOrderChainQueryParam param) {
        LambdaQueryWrapper<AppOrderChainDO> wrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(param.getOrderNo())) {
            wrapper.eq(AppOrderChainDO::getOrderNo, param.getOrderNo());
        }

        if (Objects.nonNull(param.getAdminUserId())) {
            wrapper.eq(AppOrderChainDO::getAdminUserId, param.getAdminUserId());
        }

        if (Objects.nonNull(param.getOrderType())) {
            wrapper.eq(AppOrderChainDO::getOrderType, param.getOrderType());
        }

        if (Objects.nonNull(param.getUserId())) {
            wrapper.eq(AppOrderChainDO::getUserId, param.getUserId());
        }

        if (Objects.nonNull(param.getProtocol())) {
            wrapper.eq(AppOrderChainDO::getProtocol, param.getProtocol());
        }

        if (Objects.nonNull(param.getStatus())) {
            wrapper.eq(AppOrderChainDO::getStatus, param.getStatus());
        }

        if (Objects.nonNull(param.getToAddr())) {
            wrapper.eq(AppOrderChainDO::getToAddr, param.getToAddr());
        }

        if (Objects.nonNull(param.getStartCreateTime())) {
            wrapper.ge(AppOrderChainDO::getCreateTime, param.getStartCreateTime());
        }

        if (Objects.nonNull(param.getEndCreateTime())) {
            wrapper.le(AppOrderChainDO::getCreateTime, param.getEndCreateTime());
        }

        if (Objects.nonNull(param.getStartUpdateTime())) {
            wrapper.ge(AppOrderChainDO::getUpdateTime, param.getStartUpdateTime());
        }

        if (Objects.nonNull(param.getEndUpdateTime())) {
            wrapper.le(AppOrderChainDO::getUpdateTime, param.getEndUpdateTime());
        }

        return wrapper;
    }
}
