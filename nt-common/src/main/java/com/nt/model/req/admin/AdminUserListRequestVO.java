package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "AdminUserListRequestVO", description = "系统账号列表请求实体")
public class AdminUserListRequestVO{
    @ApiModelProperty("系统账号")
    private String userName;
    @ApiModelProperty("账号状态")
    private Integer status;

}

