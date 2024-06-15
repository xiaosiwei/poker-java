package com.nt.model.req.admin;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "CreateAgentRequestVO", description = "创建代理请求实体")
public class CreateAgentRequestVO {
    @ApiModelProperty("tg用户ID")
    private Long telegramUserid;

    @ApiModelProperty("用户名称")
    private String name;

    @ApiModelProperty("登陆账号")
    private String userName;

    @ApiModelProperty("登录密码")
    private String loginPassword;

    @ApiModelProperty("tgbot名字")
    private String tgbotName;
    @ApiModelProperty("tgbot用户名")
    private String tgbotUserName;
    @ApiModelProperty("tgbot token")
    private String tgbotToken;
}
