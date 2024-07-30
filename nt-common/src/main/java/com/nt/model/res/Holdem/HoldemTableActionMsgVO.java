package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "HoldemTableActionMsgVO", description = "WSS消息-桌子内行为")
public class HoldemTableActionMsgVO {

    @ApiModelProperty("动作所属玩家ID")
    private Long playerId;

    @ApiModelProperty("动作所属座位号, 仅 act=2|-1|4 的时候有值")
    private Integer seatNo;

    @ApiModelProperty("动作：1=加入观战，2=坐下，-1=退出, 4=换座")
    private Integer act;

    @ApiModelProperty("带入金额，仅 playerAction=2 的时候有值")
    private BigDecimal amt;

    @ApiModelProperty("操作后可用金额，退出则为：0")
    private BigDecimal afterAmt;

    @ApiModelProperty("是否需要带入：仅act=5时有值")
    private Boolean needBuyIn;

    @ApiModelProperty("保位离场动作尝试时间戳，只有act=5时有值")
    private Long standUpExpireMills;

}
