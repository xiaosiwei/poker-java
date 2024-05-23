package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "ChangePayPwdReqVO", description = "修改支付密码")
public class ChangePayPwdReqVO {

    @ApiModelProperty("之前的支付密码")
    private String prePayPwd;

    @ApiModelProperty("当前支付密码")
    private String curPayPwd;
}
