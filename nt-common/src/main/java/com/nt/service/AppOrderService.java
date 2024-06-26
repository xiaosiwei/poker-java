package com.nt.service;

import com.nt.common.enums.OrderChainStatusEnum;
import com.nt.common.enums.OrderChainType;
import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.model.bo.OrderChainBO;
import com.nt.repository.wallet.domain.ChainChainOrderDO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/2/12
 **/
public interface AppOrderService {

    Long createOrder(Long adminUserId, Long userId, Long queueId, OrderChainType orderType, String fromAddr, String toAddr, Object bizObj, ProtocolTypeEnum protocolType);

    Long countByUserId(Long userId, OrderChainType orderType, LocalDateTime minCreateTime, LocalDateTime maxCreateTime, OrderChainStatusEnum status);

    Long createOrder(Long adminUserId, Long userId, Long queueId, OrderChainType orderType, String fromAddr, String toAddr,
                     Object bizObj, OrderChainStatusEnum status, BigDecimal amount, BigDecimal fee, ProtocolTypeEnum protocolType);

    Long createOrder(Long adminUserId, Long userId, Long queueId, OrderChainType orderType, String fromAddr, String toAddr,
                     Object bizObj, OrderChainStatusEnum status, ProtocolTypeEnum protocolType);

    /**
     * 更新订单状态（更新失败会抛出 RuntimeException）
     *
     * @param orderNo 订单号
     * @param status  期望更新的订单状态
     */
    boolean updateStatus(Long orderNo, String transHash, OrderChainStatusEnum status);

    boolean updateStatus(Long orderNo, String transHash, OrderChainStatusEnum status, String remark);

    boolean orderFail(Long orderNo, String remark);

    boolean orderException(Long orderNo, String remark);

    /**
     * 查询订单状态（订单号不存在则异常）
     *
     * @param orderNo 订单号
     * @return 订单状态枚举
     */
    OrderChainStatusEnum getOrderStatus(Long orderNo);

    List<OrderChainBO> getMinProcessingId();

    ChainChainOrderDO getById(Long orderChainId);

    ChainChainOrderDO getByOrderNo(Long orderNo);

    int countProcessingByQueueId(Long guildId);

    List<ChainChainOrderDO> listByToAddrAndType(String toAddr, OrderChainType chainType, OrderChainStatusEnum status, Integer limit);

    List<ChainChainOrderDO> listByUserIdAndType(Long userId, OrderChainType chainType, OrderChainStatusEnum status, Integer limit);
}
