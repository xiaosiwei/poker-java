package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "BaseActionVO", description = "基础动作信息")
public class BaseActionVO {

    @ApiModelProperty("动作超时时间戳")
    private Long expireMills;

}
