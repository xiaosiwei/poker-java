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
@ApiModel(value = "AirDropVO", description = "空投数据")
public class AirDropVO {
    @ApiModelProperty("当前总值")
    private BigDecimal amount;
    @ApiModelProperty("增速/秒")
    private BigDecimal increase;
}
