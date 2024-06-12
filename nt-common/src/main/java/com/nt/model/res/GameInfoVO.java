package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/6/11
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "GameInfoVO", description = "游戏信息")
public class GameInfoVO {

    @ApiModelProperty("房间类型：1=德州")
    private Integer roomType;

    @ApiModelProperty("游戏名称，如：德州")
    private String name;

}
