package com.nt.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PlayerGameViewDTO {

    @ApiModelProperty("桌子ID")
    private Long tableId;

    @ApiModelProperty("玩家ID")
    private Long playerId;

}
