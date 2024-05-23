package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;


@Data
@NoArgsConstructor
@ApiModel(value = "GuildStockTransInfoVO", description = "公会股票交易信息")
public class GuildStockTransInfoVO {

    @ApiModelProperty("请求ID，在提交订单时使用")
    private String requestId;

    @ApiModelProperty("公会信息")
    private GuildListResVO guildInfo;

    @ApiModelProperty("股票单价：当前实体内代表最后一股的股价")
    private BigDecimal stockPrice;

    @ApiModelProperty("股票总共价值")
    private BigDecimal totalStockPrice;

    @ApiModelProperty("平台手续费")
    private BigDecimal platFee;

    @ApiModelProperty("已经持有的股票数量")
    private Integer ownedStockNum;

    @ApiModelProperty("当前钱包BNB余额")
    private BigDecimal bnbAmount;

    @ApiModelProperty("交易的股票序号列表")
    private List<Integer> stockNoList;

    @ApiModelProperty("公会ID")
    private Long guildId;

}
