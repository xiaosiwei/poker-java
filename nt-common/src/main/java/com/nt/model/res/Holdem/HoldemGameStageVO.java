package com.nt.model.res.Holdem;

import com.nt.model.bo.game.GameSettlementBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "HoldemWssMsgVO", description = "WSS消息,处理顺序：gameAct > tableAct > stageAct > winAct > nextAct")
public class HoldemGameStageVO extends HoldemWssMsgVO {

    @ApiModelProperty("结算信息，仅游戏结束才会有数据")
    private GameSettlementBO settlementBO;

}
