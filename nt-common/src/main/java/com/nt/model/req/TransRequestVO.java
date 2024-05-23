package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "TransRequestVO", description = "交易、兑换相关请求实体")
public class TransRequestVO {
    private BigDecimal coinAmount;
}
