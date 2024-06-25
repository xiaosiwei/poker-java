package com.nt.service.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.OrderChainStatusEnum;
import com.nt.common.enums.OrderChainType;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.OrderChainBO;
import com.nt.repository.wallet.AppOrderChainRepository;
import com.nt.repository.wallet.domain.ChainChainOrderDO;
import com.nt.service.AppOrderService;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/2/12
 **/
@Slf4j
@Service
public class AppOrderServiceImpl implements AppOrderService {

    @Resource
    private AppOrderChainRepository appOrderChainRepository;

    @Override
    public Long createOrder(Long adminUserId, Long userId, Long queueId, OrderChainType orderType, String fromAddr, String toAddr, Object bizObj, ProtocolTypeEnum protocolType) {
        return this.createOrder(adminUserId, userId, queueId, orderType, fromAddr, toAddr, bizObj, OrderChainStatusEnum.WAIT_SUBMIT, protocolType);
    }

    @Override
    public Long createOrder(Long adminUserId, Long userId, Long queueId, OrderChainType orderType, String fromAddr, String toAddr,
                            Object bizObj, OrderChainStatusEnum status, ProtocolTypeEnum protocolType) {
        return this.createOrder(adminUserId, userId, queueId, orderType, fromAddr, toAddr, bizObj, status, BigDecimal.ZERO, BigDecimal.ZERO, protocolType);
    }


    @Override
    public Long createOrder(Long adminUserId, Long userId, Long queueId, OrderChainType orderType, String fromAddr, String toAddr,
                            Object bizObj, OrderChainStatusEnum status, BigDecimal amount, BigDecimal fee, ProtocolTypeEnum protocolType) {
        ChainChainOrderDO orderChainDO = new ChainChainOrderDO();
        orderChainDO.setAdminUserId(adminUserId);
        orderChainDO.setOrderNo(SimpleSnowflake.nextId());
        orderChainDO.setFromAddr(fromAddr);
        orderChainDO.setAmount(amount);
        orderChainDO.setFeeAmount(fee);
        orderChainDO.setRealAmount(amount.subtract(fee));
        orderChainDO.setProtocol(protocolType.getCode());
        orderChainDO.setToAddr(toAddr);
        orderChainDO.setQueueId(queueId);
        orderChainDO.setOrderType(orderType.getCode());
        orderChainDO.setUserId(userId);
        orderChainDO.setBizParam(null == bizObj ? null : JSON.toJSONString(bizObj));
        orderChainDO.setStatus(status.getCode());
        appOrderChainRepository.save(orderChainDO);
        return orderChainDO.getOrderNo();
    }

    @Override
    public Long countByUserId(Long userId, OrderChainType orderType, LocalDateTime minCreateTime, LocalDateTime maxCreateTime, OrderChainStatusEnum status) {
        return appOrderChainRepository.countByUserId(userId, orderType.getCode(), minCreateTime, maxCreateTime, status.getCode());
    }

    /**
     * 更新订单状态（更新失败会抛出 RuntimeException）
     *
     * @param orderNo 订单号
     * @param status  期望更新的订单状态
     */
    @Override
    public boolean updateStatus(Long orderNo, String transHash, OrderChainStatusEnum status) {
        return updateStatus(orderNo, transHash, status, "");
    }

    @Override
    public boolean updateStatus(Long orderNo, String transHash, OrderChainStatusEnum status, String remark) {
        ChainChainOrderDO orderChainDO = appOrderChainRepository.getByOrderNo(orderNo);
        if (null == orderChainDO) {
            throw new RuntimeException("invalid order no!!!");
        }
        if (!appOrderChainRepository.updateStatusById(orderChainDO.getId(), transHash, orderChainDO.getStatus(), status.getCode(), remark)) {
            throw new RuntimeException("order status update fail!!!");
        }
        return true;
    }

    @Override
    public boolean orderFail(Long orderNo, String remark) {
        if (StringUtils.isBlank(remark)) {
            throw new RuntimeException("Remark mustn't be blank!!!");
        }

        return updateStatus(orderNo, "", OrderChainStatusEnum.FAIL, remark);
    }

    @Override
    public boolean orderException(Long orderNo, String remark) {
        return updateStatus(orderNo, "", OrderChainStatusEnum.EXCEPTION, remark);
    }

    /**
     * 查询订单状态（订单号不存在则异常）
     *
     * @param orderNo 订单号
     * @return 订单状态枚举
     */
    @Override
    public OrderChainStatusEnum getOrderStatus(Long orderNo) {
        ChainChainOrderDO orderChainDO = appOrderChainRepository.getByOrderNo(orderNo);
        if (null == orderChainDO) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ORDER);
        }
        return OrderChainStatusEnum.byCode(orderChainDO.getStatus());
    }

    /**
     * 获取当前队列处理中的订单
     * @return （队列ID，订单ID）
     */
    @Override
    public List<OrderChainBO> getMinProcessingId() {
        return appOrderChainRepository.getMinProcessingId();
    }

    @Override
    public ChainChainOrderDO getById(Long orderChainId) {
        return appOrderChainRepository.getById(orderChainId);
    }

    @Override
    public ChainChainOrderDO getByOrderNo(Long orderNo) {
        return appOrderChainRepository.getByOrderNo(orderNo);
    }

    @Override
    public int countProcessingByQueueId(Long guildId) {
        return appOrderChainRepository.countProcessingByQueueId(guildId);
    }

    @Override
    public List<ChainChainOrderDO> listByUserIdAndType(Long userId, OrderChainType chainType, OrderChainStatusEnum status, Integer limit) {
        return appOrderChainRepository.listByUserIdAndType(userId, chainType.getCode(), status == null ? null : status.getCode(), limit);
    }

    @Override
    public List<ChainChainOrderDO> listByToAddrAndType(String toAddr, OrderChainType chainType, OrderChainStatusEnum status, Integer limit) {
        return appOrderChainRepository.listByToAddrAndType(toAddr, chainType.getCode(), status == null ? null : status.getCode(), limit);
    }

}
