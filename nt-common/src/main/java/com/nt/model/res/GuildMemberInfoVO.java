package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@ApiModel(value = "GuildMemberInfoVO", description = "公会成员信息信息")
public class GuildMemberInfoVO {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("总股票价值")
    private BigDecimal totalStockPrice;

    @ApiModelProperty("持有股票数量")
    private Integer stockNum;

    @ApiModelProperty("持有股票的公会数量")
    private Integer joinGuildNum;

    @ApiModelProperty("担任会长的公会数量")
    private Integer masterGuildNum;

}
