package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "HoldemWssBuyInMsgVO", description = "WSS消息-余额不足，带入提醒消息,同时用户状态更新为坐下")
public class HoldemWssBuyInMsgVO {

    @ApiModelProperty("动作所属玩家ID")
    private Long playerId;

    @ApiModelProperty("动作所属座位号")
    private Integer seatNo;

    @ApiModelProperty("当前余额")
    private BigDecimal amt;

}
