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
@ApiModel(value = "SetPayPwdReqVO", description = "设置支付密码")
public class SetPayPwdReqVO {

    @ApiModelProperty("当前支付密码")
    private String curPayPwd;
}
