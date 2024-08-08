package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel(value = "HoldemWssWinnerMsgVO", description = "WSS消息-胜利者信息")
public class HoldemWssWinnerMsgVO {

    @ApiModelProperty("胜利者列表")
    private List<WinnerInfo> winners;

    @ApiModelProperty("保险获胜金额")
    private List<WinnerInfo> incrWins = new ArrayList<>();

    @ApiModelProperty("所有玩家手牌")
    private List<SimplePlayerCard> playerCards;

    @Data
    public static class WinnerInfo {

        @ApiModelProperty("玩家ID")
        private Long playerId;

        @ApiModelProperty("金额")
        private BigDecimal amt;

        @ApiModelProperty("获胜之后余额")
        private BigDecimal afterAmt;

        @ApiModelProperty("座位号")
        private Integer seatNo;

    }
}
