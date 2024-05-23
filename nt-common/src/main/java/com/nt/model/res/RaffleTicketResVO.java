package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "RaffleTicketResVO", description = "RaffleTicket详情 (含奖励)")
public class RaffleTicketResVO {
    @ApiModelProperty(value = "提取出的最后6位数字")
    private String ticketNumbers;
    @ApiModelProperty(value = "兑奖券张数")
    private Integer coupon;
    @ApiModelProperty("RaffleTix奖励余额")
    private BigDecimal awardAmount = BigDecimal.ZERO;
    @ApiModelProperty("RaffleTix总奖励")
    private BigDecimal awardAmountTotal = BigDecimal.ZERO;
}
