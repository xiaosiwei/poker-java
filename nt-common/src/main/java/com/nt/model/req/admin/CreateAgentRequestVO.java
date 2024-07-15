package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "CreateAgentRequestVO", description = "创建代理请求实体")
public class CreateAgentRequestVO {
    @ApiModelProperty("tg用户ID")
    private Long telegramUserId;

    @ApiModelProperty("用户名称")
    private String name;

    @ApiModelProperty("登陆账号")
    private String userName;

    @ApiModelProperty("登录密码")
    private String loginPassword;

    @ApiModelProperty("平台抽成比例")
    private BigDecimal dividendRate;

    @ApiModelProperty("tgbot名字")
    private String tgBotName;
    @ApiModelProperty("tgbot用户名")
    private String tgBotUserName;
    @ApiModelProperty("tgbot token")
    private String tgBotToken;
}
