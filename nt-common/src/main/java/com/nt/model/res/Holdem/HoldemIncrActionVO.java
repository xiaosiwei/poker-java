package com.nt.model.res.Holdem;

import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "HoldemIncrActionVO", description = "WSS消息-保险动作信息")
public class HoldemIncrActionVO {

    @ApiModelProperty("可买保险玩家ID")
    private Long playerId;

    @ApiModelProperty("可买保险座位号")
    private Integer seatNo;

    @ApiModelProperty("玩家手牌")
    private List<PlayerCard> handCards;

    @ApiModelProperty("其他玩家手牌中的outs")
    private List<Card> otherCards4Out;

    @ApiModelProperty("其他玩家手牌(非outs)")
    private List<Card> otherCards;

    @ApiModelProperty("公牌")
    private List<Card> commCards;

    @ApiModelProperty("outs牌列表")
    private List<Card> outs;

    @ApiModelProperty("赔率")
    private BigDecimal odds;

    @ApiModelProperty("保险需要支付的金额")
    private BigDecimal incrAmount;


    @Data
    public static class PlayerCard {
        @ApiModelProperty("持卡")
        private List<Card> holdCards;

        @ApiModelProperty("玩家ID")
        private Long playerId;

        @ApiModelProperty("玩家名称")
        private String name;
    }

}
