package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@ApiModel(value = "PlayerActionReqVO", description = "用户行为请求实体")
public class PlayerActionReqVO extends TableActionReqVO {
    private Long gameId;
    private Integer playerAction;
    private BigDecimal amount;
}
