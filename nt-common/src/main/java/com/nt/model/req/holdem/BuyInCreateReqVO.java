package com.nt.model.req.holdem;

import io.swagger.annotations.ApiModel;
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
@ApiModel(value = "BuyInCreateReqVO", description = "进桌请求实体")
public class BuyInCreateReqVO {
    @ApiModelProperty("房间ID")
    private Long tableId;
    @ApiModelProperty("是否需要开通密码房")
    private Boolean needPassword;
    @ApiModelProperty("桌子密码")
    private String password;
    @ApiModelProperty("座位号")
    private Integer seatNo;
    @ApiModelProperty("带入金额")
    private BigDecimal buyInAmount;
    @ApiModelProperty("规则 - 自定义房间时可用")
    private TableRuleReqVO tableRuleReqVO;
}
