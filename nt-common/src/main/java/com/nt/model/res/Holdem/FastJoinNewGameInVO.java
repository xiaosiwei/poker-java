package com.nt.model.res.Holdem;

import com.nt.model.res.BaseActionVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "FaseJoinNewGameInVO", description = "WSS消息-快速加入其他游戏")
public class FastJoinNewGameInVO extends BaseActionVO {

    @ApiModelProperty("动作所属玩家ID")
    private Long playerId;

    @ApiModelProperty("动作所属座位号")
    private Integer seatNo;

}
