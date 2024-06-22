package com.nt.model.bo;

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

}
