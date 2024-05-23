package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "GiveCoinReqVO", description = "赠送金币")
public class GiveCoinReqVO {

    @ApiModelProperty("目标用户ID")
    private Long userId;

    @ApiModelProperty("金额")
    private BigDecimal amount;

}
