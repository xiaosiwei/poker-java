package com.nt.model.bo.game.holdem;

import com.nt.model.bo.game.AbstractPlayerBO;
import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HoldemPlayerBO extends AbstractPlayerBO {
    @ApiModelProperty("是否弃权 0:没弃权；1:弃权")
    private Integer folded;

    @ApiModelProperty("是否ALL-IN 0:否；1:是")
    private Integer hasAllIn;

    @ApiModelProperty("持卡")
    private List<Card> holdCards;
    @ApiModelProperty("当前总注额")
    private BigDecimal currentBet;
}
