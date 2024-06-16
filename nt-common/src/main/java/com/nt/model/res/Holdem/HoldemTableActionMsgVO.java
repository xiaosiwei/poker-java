package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel(value = "HoldemTableActionMsgVO", description = "WSS消息-桌子内行为")
public class HoldemTableActionMsgVO extends TableInfoResVO {

    @ApiModelProperty("动作所属玩家ID")
    private Integer playerId;

    @ApiModelProperty("动作所属座位号, 仅 playerAction=2|-1 的时候有值")
    private Integer seatNo;

    @ApiModelProperty("动作：1=加入观战，2=坐下，-1=退出")
    private Integer act;

    @ApiModelProperty("带入金额，仅 playerAction=2 的时候有值")
    private BigDecimal amt;

    @ApiModelProperty("操作后可以用金额，退出则为：0")
    private BigDecimal afterAmt;

}
