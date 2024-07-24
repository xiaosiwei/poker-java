package com.nt.model.res.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemGamePlayerListResVO", description = "游戏详情玩家列表返回实体")
public class AdminHoldemGamePlayerListResVO {
    @ApiModelProperty("玩家TelegramID")
    private Long telegramUserId;
    @ApiModelProperty("玩家昵称")
    private String name = "";
    @ApiModelProperty("玩家头像")
    private String avatar = "";
    @ApiModelProperty("下注总金额")
    private BigDecimal currentBet = BigDecimal.ZERO;
    @ApiModelProperty("游戏收入")
    private BigDecimal gameWinAmount = BigDecimal.ZERO;
    @ApiModelProperty("实际收入")
    private BigDecimal actualWinAmount = BigDecimal.ZERO;
    @ApiModelProperty("保险支付金额")
    private BigDecimal incrPayAmount = BigDecimal.ZERO;
    @ApiModelProperty("保险收入金额")
    private BigDecimal IncrOddsAmount = BigDecimal.ZERO;
    @ApiModelProperty("直推分红")
    private BigDecimal dividendAmountRefer = BigDecimal.ZERO;
    @ApiModelProperty("代理分红")
    private BigDecimal dividendAmountAgent = BigDecimal.ZERO;
    @ApiModelProperty("是否赢家")
    private Boolean isWinner = false;
}
