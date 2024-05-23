package com.nt.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
@ApiModel(value = "BaseContractDTO", description = "合约信息")
public class BaseContractDTO {

    @ApiModelProperty("合约地址")
    private String contractAddr;

    @ApiModelProperty("合约ABI")
    private String abi;

}
