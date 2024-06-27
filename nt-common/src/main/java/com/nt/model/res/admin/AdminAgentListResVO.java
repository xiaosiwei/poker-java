package com.nt.model.res.admin;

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
public class AdminAgentListResVO extends AdminUserDO {

    @ApiModelProperty("机器人名称(展示用)")
    private String tgBotName;

    @ApiModelProperty("机器人账号")
    private String tgBotUserName;

    @ApiModelProperty("凭证")
    private String tgBotToken;

    @ApiModelProperty("推广人数")
    private Integer leaderMemberCount;
}
