package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "QuickJoinParamVO", description = "快速场就绪参数")
public class QuickJoinParamVO {

    @ApiModelProperty("桌子类型")
    private Integer tableType;

    @ApiModelProperty("桌子规模")
    private Integer tableScale;

    @ApiModelProperty("钱包类型")
    private Integer walletType;

    @ApiModelProperty("玩家数量限制")
    private Integer playerNumLimit;

}
