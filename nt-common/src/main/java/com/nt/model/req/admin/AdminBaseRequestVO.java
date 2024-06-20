package com.nt.model.req.admin;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AdminBaseRequestVO {
    @ApiModelProperty("代理ID - 供管理员使用")
    private Long adminUserId;
    @ApiModelProperty("代理商账号")
    private String adminUserName;
}
