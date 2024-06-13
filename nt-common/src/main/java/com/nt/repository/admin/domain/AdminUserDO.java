package com.nt.repository.admin.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_admin_user")
public class AdminUserDO extends BaseDO {
    @ApiModelProperty("用户名称")
    private String name;

    @ApiModelProperty("推荐码")
    private String referCode;

    @ApiModelProperty("登陆账号")
    private String userName;

    @ApiModelProperty("登录密码")
    private String loginPassword;

    @ApiModelProperty("盐值")
    private String salt;

    @ApiModelProperty("用户状态：0=冻结，1=正常")
    private Integer status;

    @TableField(exist = false)
    private String token;

    @ApiModelProperty("上级管理ID")
    private Long adminUserId;

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("对应UserID")
    private Long appUserId;
}
