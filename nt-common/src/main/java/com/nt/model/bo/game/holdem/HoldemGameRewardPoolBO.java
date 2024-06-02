package com.nt.model.bo.game.holdem;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HoldemGameRewardPoolBO {

    @ApiModelProperty("奖池金额")
    private BigDecimal amount = BigDecimal.ZERO;

    @ApiModelProperty("该奖池应该分红金额")
    private BigDecimal dividendAmount = BigDecimal.ZERO;

    @ApiModelProperty("奖池金额明细MAP")
    private Map<Long, BigDecimal> amountMap = new HashMap<>();

    @ApiModelProperty("奖池参与玩家ID列表")
    private List<Long> playerIds = new ArrayList<>();

    @ApiModelProperty("胜者玩家ID列表")
    private List<Long> winnerPlayerIds = new ArrayList<>();

    @ApiModelProperty("奖池编号")
    private int poolNo;

}
