package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "InnerWalletVO", description = "用户内场钱包信息")
public class InnerWalletVO {

    @ApiModelProperty("内场钱包地址")
    private String addr;

    @ApiModelProperty("matic余额")
    private BigDecimal maticAmount;

    @ApiModelProperty("d09余额")
    private BigDecimal d09Amount;
}
