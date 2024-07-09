package com.nt.model.res.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminCustomResVO", description = "代理客服配置")
public class AdminCustomResVO {

    @ApiModelProperty("TG账号")
    private String tgAccount;
}
