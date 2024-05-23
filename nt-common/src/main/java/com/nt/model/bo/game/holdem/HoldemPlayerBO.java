package com.nt.model.bo.game.holdem;

import com.nt.common.enums.game.PlayerStatus;
import com.nt.model.bo.game.AbstractPlayerBO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class HoldemPlayerBO extends AbstractPlayerBO {
    @ApiModelProperty("是否弃权 0:没弃权；1:弃权")
    private Integer folded;
    @ApiModelProperty("持卡")
    private String holdCards;
    @ApiModelProperty("当前总注额")
    private BigDecimal currentBet;
    @ApiModelProperty("座位号")
    private Integer seatNo;
}
