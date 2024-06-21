package com.nt.model.res.Holdem;

import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "SimplePlayerCard", description = "玩家简单持卡情况")
public class SimplePlayerCard {

    @ApiModelProperty("持卡")
    private List<Card> holdCards;

    @ApiModelProperty("玩家ID")
    private Long playerId;

    @ApiModelProperty("玩家名称")
    private String name;

    @ApiModelProperty("座位号")
    private Integer seatNo;

    public SimplePlayerCard(HoldemPlayerResVO playerResVO) {
        this.holdCards = playerResVO.getHoldCards();
        this.playerId = playerResVO.getId();
        this.name = playerResVO.getName();
        this.seatNo = playerResVO.getSeatNo();
    }
}