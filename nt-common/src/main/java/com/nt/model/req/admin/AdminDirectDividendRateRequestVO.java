package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminDirectDividendRateRequestVO", description = "管理员设置直推用户比例")
public class AdminDirectDividendRateRequestVO {

    @ApiModelProperty("分成比例：最大0.04, 最小0")
    private BigDecimal dividendRate;
}
