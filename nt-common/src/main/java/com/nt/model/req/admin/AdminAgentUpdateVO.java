package com.nt.model.req.admin;

import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.admin.domain.AppNoticeDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@ApiModel(value = "AdminAgentUpdateVO", description = "代理商更新请求实体")
public class AdminAgentUpdateVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty("昵称")
    private String name;

    @ApiModelProperty("用户状态：0=冻结，1=正常")
    private Integer status;

    @ApiModelProperty("tg用户ID")
    private Long telegramUserId;

    @ApiModelProperty("机器人名称(展示用)")
    private String tgBotName;

    @ApiModelProperty("机器人账号")
    private String tgBotUserName;

    @ApiModelProperty("凭证")
    private String tgBotToken;

    @ApiModelProperty("代理抽成比例")
    private BigDecimal dividendRate;
}
