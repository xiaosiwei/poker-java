package com.nt.model.res.Holdem;

import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "HoldemWssGameActionMsgVO", description = "WSS消息-游戏对局内行为")
public class HoldemWssGameActionMsgVO {

    @ApiModelProperty("动作所属玩家ID")
    private Integer playerId;

    @ApiModelProperty("动作所属座位号")
    private Integer seatNo;

    /**
     * @see HoldemPlayerAction
     */
    @ApiModelProperty("动作：0=CHECK, 5=CALL, 6=RAISE, 7=FOLD, 8=ALL_IN")
    private Integer act;

    @ApiModelProperty("注额，仅：playerAction=5|6|8 时有值")
    private BigDecimal amt;

    @ApiModelProperty("操作后可用余额")
    private BigDecimal afterAmt;

}
