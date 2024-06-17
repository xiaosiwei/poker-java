package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "TableInfoReqVO", description = "桌子详情求求")
public class TableInfoReqVO {

    @ApiModelProperty("桌子ID")
    private Long tableId;

}
