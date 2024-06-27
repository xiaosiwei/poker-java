package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@ApiModel(value = "AdminUserUpdateRequestVO", description = "系统账号更新提交实体")
public class AdminUserUpdateRequestVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty("昵称")
    private String name;

    @ApiModelProperty("用户状态：0=冻结，1=正常")
    private Integer status;
}

