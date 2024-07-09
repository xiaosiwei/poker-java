package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminCustomRequestVO", description = "代理客服配置")
public class AdminCustomRequestVO {

    @ApiModelProperty("TG账号")
    private String tgAccount;
}
