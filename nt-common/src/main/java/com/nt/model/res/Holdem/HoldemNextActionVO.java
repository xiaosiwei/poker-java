package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "HoldemNextActionVO", description = "WSS消息-下一个动作信息")
public class HoldemNextActionVO {

    @ApiModelProperty("动作所属玩家ID")
    private Integer playerId;

    @ApiModelProperty("动作所属座位号")
    private Integer seatNo;

    @ApiModelProperty("可选的动作列表")
    private List<Integer> acts;

}
