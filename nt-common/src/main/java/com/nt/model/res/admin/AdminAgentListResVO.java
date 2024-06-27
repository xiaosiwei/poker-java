package com.nt.model.res.admin;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nt.repository.admin.domain.AdminUserDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminAgentListResVO", description = "代理商列表返回实体")
public class AdminAgentListResVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty("代理商账号")
    private String userName;

    @ApiModelProperty("昵称")
    private String name;

    @ApiModelProperty("TgId")
    private Long telegramUserId;

    @ApiModelProperty("机器人名称(展示用)")
    private String tgBotName;

    @ApiModelProperty("机器人账号")
    private String tgBotUserName;

    @ApiModelProperty("凭证")
    private String tgBotToken;

    @ApiModelProperty("代理抽成比例")
    private BigDecimal dividendRate;

    @ApiModelProperty("推广人数")
    private Long leaderMemberCount;

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    @ApiModelProperty("用户状态：0=冻结，1=正常")
    private Integer status;
}
