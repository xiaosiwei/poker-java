package com.nt.repository.user.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_app_user")
@ApiModel(value = "AppUserDO", description = "用户信息")
public class AppUserDO extends BaseDO {

    @ApiModelProperty("性别：1=男，2=女")
    private Integer sex;

    @ApiModelProperty("用户头像")
    private String avatar;

    @ApiModelProperty("用户名称")
    private String name;

    /**
     * @see com.nt.common.enums.UserTypeEnum
     */
    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("推荐码")
    private String referCode;

    @ApiModelProperty("手机号码")
    private String mobile;

    @ApiModelProperty("登陆账号")
    private String account;

    @ApiModelProperty("用户推荐链")
    private String referChain;

    @ApiModelProperty("推荐人用户ID")
    private Long referUserId;

    @ApiModelProperty("会员等级")
    private Integer vipLevel;

    @ApiModelProperty("所属telegram用户ID")
    private Long telegramUserId;

    @ApiModelProperty("登录密码")
    private String loginPassword;

    @ApiModelProperty("支付密码")
    private String payPassword;

    @ApiModelProperty("盐值")
    private String salt;

    @ApiModelProperty("用户状态：0=冻结，1=正常")
    private Integer status;

    @TableField(exist = false)
    private String token;

    @ApiModelProperty("最后登录时间")
    private LocalDateTime lastLoginTime;
}
