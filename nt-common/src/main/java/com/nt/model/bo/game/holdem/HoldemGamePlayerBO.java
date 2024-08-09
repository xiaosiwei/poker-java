package com.nt.model.bo.game.holdem;

import com.nt.model.bo.game.AbstractPlayerBO;
import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private BigDecimal incrOddsAmount = BigDecimal.ZERO;

    @ApiModelProperty("转牌圈保险")
    private Incr flopIncr;

    @ApiModelProperty("河牌圈保险")
    private Incr riverIncr;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Incr {

        @ApiModelProperty("outs")
        private List<Card> outs;

        @ApiModelProperty("保险支付金额")
        private BigDecimal payAmt = BigDecimal.ZERO;

        @ApiModelProperty("保险赔付金额")
        private BigDecimal oddsAmt = BigDecimal.ZERO;

        @ApiModelProperty("赔率")
        private BigDecimal odds;

        @ApiModelProperty("保险状态")
        private Integer incrStatus;

        @ApiModelProperty("奖池编号")
        private Integer poolNo;
    }
}
