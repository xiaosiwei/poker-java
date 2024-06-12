package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "PwdBuyInReqVO", description = "进桌子使用密码")
public class PwdBuyInReqVO extends BuyInReqVO {

    @ApiModelProperty("密码")
    private String password;
}
