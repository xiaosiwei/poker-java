package com.nt.model.res.admin;

import com.nt.repository.admin.domain.AdminUserDO;
import io.swagger.annotations.ApiModelProperty;
import java.time.LocalDateTime;

public class AdminUserListResVO{
    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty("系统账号")
    private String userName;

    @ApiModelProperty("昵称")
    private String name;

    @ApiModelProperty("用户状态：0=冻结，1=正常")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;
}
