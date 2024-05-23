package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;


@Data
@NoArgsConstructor
@ApiModel(value = "GuildStockPricesResVO", description = "股票价格计算对象响应")
public class GuildStockPricesResVO {

    @ApiModelProperty(value = "公会ID")
    private Long guildId;

    @ApiModelProperty(value = "股票数量")
    private Integer stockNum;

    @ApiModelProperty(value = "每股股票价值")
    private List<BigDecimal> priceList;

}
