package com.nt.model.res.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminDirectDividendRateResVO", description = "代理客服配置")
public class AdminDirectDividendRateResVO {

    @ApiModelProperty("分成比例：前端在设置界面给个提示：最小 0，最大只能 0.04")
    private BigDecimal dividendRate;
}
