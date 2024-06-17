package com.nt.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class HoldemPlayerReadyDTO {

    @ApiModelProperty("桌子ID")
    private Long tableId;

    @ApiModelProperty("玩家ID")
    private List<Long> playerIds;

    public HoldemPlayerReadyDTO(Long tableId) {
        this.tableId = tableId;
        this.playerIds = new ArrayList<>();
    }
}
