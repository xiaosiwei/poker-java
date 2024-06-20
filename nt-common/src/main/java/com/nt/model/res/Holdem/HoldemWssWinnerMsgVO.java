package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "HoldemWssWinnerMsgVO", description = "WSS消息-胜利者信息")
public class HoldemWssWinnerMsgVO {

    @ApiModelProperty("胜利者列表")
    private List<WinnerInfo> winners;

    // TODO: 2024/6/20 待补充每个玩家的持卡情况

    @Data
    public static class WinnerInfo {

        @ApiModelProperty("玩家ID")
        private Long playerId;

        @ApiModelProperty("金额")
        private BigDecimal amt;

        @ApiModelProperty("座位号")
        private Integer seatNo;

    }

}
