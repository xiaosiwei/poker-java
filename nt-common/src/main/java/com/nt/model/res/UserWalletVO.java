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
@ApiModel(value = "UserWalletVO", description = "用户钱包信息")
public class UserWalletVO {

    @ApiModelProperty("充值地址")
    private String publicAddress;

    @ApiModelProperty("usdt余额")
    private BigDecimal usdtAmount;

    @ApiModelProperty("金币余额")
    private BigDecimal coinAmount;

}
