package com.nt.model.bo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/2/13
 **/
@Data
public class Usdt2EnergyOrderBO {

    /**
     * 能量金额
     */
    private BigDecimal energyAmount;

    /**
     * 支付usdt金额
     */
    private BigDecimal usdtAmount;

    /**
     * 产生的DIGIT空投数量
     */
    private BigDecimal airDropAmount;

}
