package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@ApiModel(value = "GuildOpInfoVO", description = "公会操作条件信息")
public class GuildOpInfoVO {

    @ApiModelProperty("是否可购买")
    private Boolean canBuy;

    @ApiModelProperty("是否可售卖")
    private Boolean canSale;

    @ApiModelProperty("是否可总助力")
    private Boolean canBoost;

}
