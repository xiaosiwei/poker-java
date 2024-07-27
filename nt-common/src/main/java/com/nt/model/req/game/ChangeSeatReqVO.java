package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "ChangeSeatReqVO", description = "换座位请求实体")
public class ChangeSeatReqVO extends TableActionReqVO {

    @ApiModelProperty("座位号")
    private Integer seatNo;

}
