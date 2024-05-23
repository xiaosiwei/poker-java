package com.nt.model.res;

import com.nt.model.dto.D09Config;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ContractResponseVO", description = "合约信息")
public class ContractResponseVO {

    @ApiModelProperty("USDT合约信息")
    private D09Config d09Config;

}
