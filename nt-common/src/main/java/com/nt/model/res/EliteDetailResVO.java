package com.nt.model.res;

import com.nt.common.enums.EliteLevelType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "EliteDetailResVO", description = "Elite信息")
public class EliteDetailResVO {
    /**
     * @see EliteLevelType
     */
    @ApiModelProperty("当前会员等级")
    private Integer elite = 0;

    @ApiModelProperty("elite的权重 (份数)")
    private Integer eliteValue = 0;

    @ApiModelProperty("EliteX的权重 (份数)")
    private Integer eliteXValue = 0;

    @ApiModelProperty("LP详情")
    private LpDetailResVO lpDetail;

    @ApiModelProperty("Leader地址")
    private String leaderAddress;

    @ApiModelProperty("eliteX奖励余额")
    private BigDecimal awardAmount = BigDecimal.ZERO;

    @ApiModelProperty("eliteX奖励总量")
    private BigDecimal eliteAmountTotal = BigDecimal.ZERO;
}
