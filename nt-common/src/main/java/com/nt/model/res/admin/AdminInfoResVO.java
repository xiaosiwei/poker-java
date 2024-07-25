package com.nt.model.res.admin;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "AdminInfoResVO", description = "管理员信息")
public class AdminInfoResVO {


    @ApiModelProperty("用户名称")
    private String name;

    @ApiModelProperty("登陆账号")
    private String userName;

    @ApiModelProperty("用户状态：0=冻结，1=正常")
    private Integer status;

    @ApiModelProperty("用户类型")
    private Integer userType;

    @ApiModelProperty("用户登录token")
    private String token;

    @ApiModelProperty("我的链接")
    private String referLink;
}
