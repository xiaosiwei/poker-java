package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ExChargeReqVO", description = "货币交换")
public class ExChargeReqVO {

    @ApiModelProperty("金额")
    private BigDecimal amount;

}
