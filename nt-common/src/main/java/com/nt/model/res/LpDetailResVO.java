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
@ApiModel(value = "LpDetailResVO", description = "LP详情")
public class LpDetailResVO {

    @ApiModelProperty("LP数量")
    private BigDecimal lpBalance = BigDecimal.ZERO;

    @ApiModelProperty("LP换算后matic数量")
    private BigDecimal maticBalance = BigDecimal.ZERO;

    @ApiModelProperty("LP换算后D09数量")
    private BigDecimal d09Balance = BigDecimal.ZERO;

}
