package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "PlayerActionReqVO", description = "进桌退桌请求实体")
public class PlayerActionReqVO extends TableActionReqVO {

}
