package com.nt.repository.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.OrderChainStatusEnum;
import com.nt.model.bo.OrderChainBO;
import com.nt.model.query.AppChainOrderQueryParam;
import com.nt.repository.wallet.AppOrderChainRepository;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import com.nt.repository.wallet.mapper.AppOrderChainMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Repository
@Slf4j
public class AppOrderChainRepositoryImpl extends ServiceImpl<AppOrderChainMapper, ChainChainOrderDO> implements AppOrderChainRepository {

    @Override
    public ChainChainOrderDO getByOrderNo(Long orderNo) {
        LambdaQueryWrapper<ChainChainOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainChainOrderDO::getOrderNo, orderNo);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }

    @Override
    public boolean updateStatusById(Long id, String from, String transHash, Integer oldStatus, Integer newStatus, String remark) {
        LambdaQueryWrapper<ChainChainOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainChainOrderDO::getId, id);
        wrapper.eq(ChainChainOrderDO::getStatus, oldStatus);
        ChainChainOrderDO update = new ChainChainOrderDO();
        update.setStatus(newStatus);
        update.setUpdateTime(LocalDateTime.now());
        if (StringUtils.isNotBlank(from)) {
            update.setFromAddr(from);
        }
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
        LambdaQueryWrapper<ChainChainOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainChainOrderDO::getQueueId, queueId);
        wrapper.in(ChainChainOrderDO::getStatus, Arrays.asList(OrderChainStatusEnum.WAIT_SUBMIT.getCode(),
                OrderChainStatusEnum.WAIT_CONFIRM.getCode()));
        return (int) this.count(wrapper);
    }

    @Override
    public List<ChainChainOrderDO> listByToAddrAndType(String toAddr, Integer type, Integer status, Integer limit) {
        LambdaQueryWrapper<ChainChainOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainChainOrderDO::getToAddr, toAddr);
        wrapper.eq(ChainChainOrderDO::getOrderType, type);
        if (null != status) {
            wrapper.eq(ChainChainOrderDO::getStatus, status);
        }
        wrapper.orderByDesc(ChainChainOrderDO::getId);
        wrapper.last("LIMIT " + limit);
        return list(wrapper);

    }

    @Override
    public List<ChainChainOrderDO> listByUserIdAndType(Long userId, Integer type, Integer status, Integer limit) {
        LambdaQueryWrapper<ChainChainOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainChainOrderDO::getUserId, userId);
        wrapper.eq(ChainChainOrderDO::getOrderType, type);
        if (null != status) {
            wrapper.eq(ChainChainOrderDO::getStatus, status);
        }
        wrapper.ge(ChainChainOrderDO::getCreateTime, LocalDateTime.now().minusDays(3)); //只查询最近三天的数据
        wrapper.orderByDesc(ChainChainOrderDO::getId);
        wrapper.last("LIMIT " + limit);
        return list(wrapper);
    }

    @Override
    public IPage<ChainChainOrderDO> pageByParam(AppChainOrderQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<ChainChainOrderDO> wrapper = buildWrapperByParam(param);
        wrapper.in(CollectionUtils.isNotEmpty(param.getUserIds()), ChainChainOrderDO::getUserId, param.getUserIds());
        IPage<ChainChainOrderDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    @Override
    public Long countByUserId(Long userId, Integer orderType, LocalDateTime minCreateTime, LocalDateTime maxCreateTime, Integer status) {
        LambdaQueryWrapper<ChainChainOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChainChainOrderDO::getUserId, userId);
        wrapper.eq(null != orderType, ChainChainOrderDO::getOrderType, orderType);
        wrapper.ge(null != minCreateTime, ChainChainOrderDO::getCreateTime, minCreateTime);
        wrapper.le(null != maxCreateTime, ChainChainOrderDO::getCreateTime, maxCreateTime);
        wrapper.eq(null != status, ChainChainOrderDO::getStatus, status);
        return count(wrapper);
    }

    private LambdaQueryWrapper<ChainChainOrderDO> buildWrapperByParam(AppChainOrderQueryParam param) {
        LambdaQueryWrapper<ChainChainOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(param.getOrderNo()), ChainChainOrderDO::getOrderNo, param.getOrderNo());
        wrapper.eq(Objects.nonNull(param.getAdminUserId()), ChainChainOrderDO::getAdminUserId, param.getAdminUserId());
        wrapper.eq(Objects.nonNull(param.getOrderType()), ChainChainOrderDO::getOrderType, param.getOrderType());
        wrapper.eq(Objects.nonNull(param.getUserId()), ChainChainOrderDO::getUserId, param.getUserId());
        wrapper.eq(Objects.nonNull(param.getProtocol()), ChainChainOrderDO::getProtocol, param.getProtocol());
        wrapper.eq(Objects.nonNull(param.getStatus()), ChainChainOrderDO::getStatus, param.getStatus());
        wrapper.eq(Objects.nonNull(param.getToAddr()), ChainChainOrderDO::getToAddr, param.getToAddr());
        wrapper.ge(Objects.nonNull(param.getStartCreateTime()), ChainChainOrderDO::getCreateTime, param.getStartCreateTime());
        wrapper.le(Objects.nonNull(param.getEndCreateTime()), ChainChainOrderDO::getCreateTime, param.getEndCreateTime());
        wrapper.ge(Objects.nonNull(param.getStartUpdateTime()), ChainChainOrderDO::getUpdateTime, param.getStartUpdateTime());
        wrapper.le(Objects.nonNull(param.getEndUpdateTime()), ChainChainOrderDO::getUpdateTime, param.getEndUpdateTime());
        wrapper.in(CollectionUtils.isNotEmpty(param.getUserIds()), ChainChainOrderDO::getUserId, param.getUserIds());

        return wrapper;
    }
}
