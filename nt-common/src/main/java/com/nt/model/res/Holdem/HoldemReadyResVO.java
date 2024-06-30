package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "HoldemReadyResVO", description = "用户就绪游戏响应")
public class HoldemReadyResVO {

    @ApiModelProperty("是否成功加入游戏")
    private Boolean joined = false;

    @ApiModelProperty("是否需要买入")
    private Boolean needBuyIn = false;

}
