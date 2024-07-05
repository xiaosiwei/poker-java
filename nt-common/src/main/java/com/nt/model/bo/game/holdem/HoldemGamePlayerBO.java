package com.nt.model.bo.game.holdem;

import com.nt.model.bo.game.AbstractPlayerBO;
import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class HoldemGamePlayerBO extends AbstractPlayerBO {

    @ApiModelProperty("座位号")
    private Integer seatNo;

    @ApiModelProperty("是否弃权 0:没弃权；1:弃权")
    private Integer folded = 0;

    @ApiModelProperty("是否ALL-IN 0:否；1:是")
    private Integer hasAllIn = 0;

    @ApiModelProperty("持卡")
    private List<Card> holdCards = new ArrayList<>();

    @ApiModelProperty("当前总注额")
    private BigDecimal currentBet = BigDecimal.ZERO;
}
