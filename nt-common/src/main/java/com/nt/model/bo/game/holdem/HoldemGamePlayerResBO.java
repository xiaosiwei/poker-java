package com.nt.model.bo.game.holdem;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HoldemGamePlayerResBO {

    @ApiModelProperty("累计下注金额")
    private BigDecimal amount;

    @ApiModelProperty("玩家ID")
    private Long playerId;

    @ApiModelProperty("是否弃牌")
    private Boolean isFold;

}
