package com.nt.model.bo.game.holdem;

import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.model.bo.game.AbstractPlayerBO;
import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class HoldemGamePlayerBO extends AbstractPlayerBO {

    @ApiModelProperty("持卡")
    private List<Card> holdCards = new ArrayList<>();

    @ApiModelProperty("当前总注额")
    private BigDecimal currentBet = BigDecimal.ZERO;

    @ApiModelProperty("保险支付金额")
    private BigDecimal incrPayAmount = BigDecimal.ZERO;

    @ApiModelProperty("保险赔付金额")
    private BigDecimal IncrOddsAmount = BigDecimal.ZERO;

    @ApiModelProperty("保险状态")
    private Integer incrStatus;
}
