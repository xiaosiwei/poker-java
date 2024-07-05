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
@ApiModel(value = "PlayerActionReqVO", description = "用户行为请求实体")
public class PlayerActionReqVO {

    @ApiModelProperty("桌子ID")
    private Long tableId;

    @ApiModelProperty("游戏ID")
    private Long gameId;

    @ApiModelProperty("动作")
    private Integer playerAction;

    @ApiModelProperty("金额，可选，若传入则必须大于0")
    private BigDecimal amount;
}
