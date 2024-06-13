package com.nt.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AdminTokenDTO extends BaseDO {

    @ApiModelProperty("所属APP用户ID")
    private Long appUserId;

    @ApiModelProperty("用户名称")
    private String name;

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

    @ApiModelProperty("用户类型")
    private Integer userType;
}
