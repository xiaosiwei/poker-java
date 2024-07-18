package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "BuyIneReqVO", description = "进桌请求实体")
public class BuyInReqVO extends TableActionReqVO {

    @ApiModelProperty("座位号")
    private Integer seatNo;

    @ApiModelProperty("带入金额")
    private BigDecimal buyInAmount;

    @ApiModelProperty("经度")
    private Double lat;

    @ApiModelProperty("纬度")
    private Double lng;

}
