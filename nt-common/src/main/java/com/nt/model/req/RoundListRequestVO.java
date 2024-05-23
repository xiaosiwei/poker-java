package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "RoundListRequestVO", description = "查询轮次列表")
public class RoundListRequestVO {

    @ApiModelProperty(value = "类型：1=全部历史，2=我参与的", required = true)
    private Integer type;

    @ApiModelProperty(value = "类型：1=中奖，2=未中奖")
    Integer matchType;
}
