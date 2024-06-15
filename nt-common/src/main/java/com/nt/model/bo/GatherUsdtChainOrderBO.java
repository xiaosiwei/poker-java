package com.nt.model.bo;

import com.nt.common.enums.ProtocolTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Data
public class GatherUsdtChainOrderBO {

    /**
     * 归集订单ID
     */
    private Long gatherId;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 接收地址
     */
    private String recptAddr;

    /**
     * 提现协议
     */
    private ProtocolTypeEnum protocolType;

}
