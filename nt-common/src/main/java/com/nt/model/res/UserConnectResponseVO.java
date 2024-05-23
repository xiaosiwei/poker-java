package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "UserConnectResponseVO", description = "连接钱包返回结果")
public class UserConnectResponseVO {
    @ApiModelProperty("token")
    private String d09token;
    @ApiModelProperty("是否需要填入推荐码弹窗")
    private Boolean needRefer;
}
