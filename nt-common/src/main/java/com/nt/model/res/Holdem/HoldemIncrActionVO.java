package com.nt.model.res.Holdem;

import com.nt.model.bo.game.Card;
import com.nt.model.res.BaseActionVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "HoldemIncrActionVO", description = "WSS消息-保险动作信息")
public class HoldemIncrActionVO extends BaseActionVO {

    @ApiModelProperty("可买保险玩家ID")
    private Long playerId;

    @ApiModelProperty("可买保险座位号")
    private Integer seatNo;

    @ApiModelProperty("保险状态：1=无需购买，2=购买中，3=购买完成，4=放弃保险")
    private Integer incrStatus;

    @ApiModelProperty("玩家手牌：incrStatus=2时有值")
    private List<SimplePlayerCard> handCards;

    @ApiModelProperty("其他玩家手牌中的outs：incrStatus=2时有值")
    private List<Card> otherCards4Out;

    @ApiModelProperty("其他玩家手牌(非outs)：incrStatus=2时有值")
    private List<Card> otherCards;

    @ApiModelProperty("公牌：incrStatus=2时有值")
    private List<Card> commCards;

    @ApiModelProperty("outs牌列表：incrStatus=2时有值")
    private List<Card> outs;

    @ApiModelProperty("赔率：incrStatus=2时有值")
    private BigDecimal odds;

    @ApiModelProperty("需要支付的金额：incrStatus=2时有值")
    private BigDecimal incrAmount;

    @ApiModelProperty("底池金额")
    private BigDecimal poolAmount;

    @ApiModelProperty("玩家注额")
    private BigDecimal playerBetAmount;

    @ApiModelProperty("购买保险的可选项")
    private List<IncrItem> incrItems;

    @ApiModelProperty("文字提示")
    private String remark;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncrItem {

        private Boolean enable;

        private String title;

        private BigDecimal amount;

    }

}
