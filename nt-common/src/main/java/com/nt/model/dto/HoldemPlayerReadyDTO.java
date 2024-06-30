package com.nt.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
public class HoldemPlayerReadyDTO {

    @ApiModelProperty("桌子ID")
    private Long tableId;

    @ApiModelProperty("玩家ID")
    private Set<Long> playerIds;

    @ApiModelProperty("开始匹配时间戳，超过3秒，强制开始游戏")
    private Long beginMatchMills;

    public HoldemPlayerReadyDTO(Long tableId) {
        this.tableId = tableId;
        this.beginMatchMills = System.currentTimeMillis();
        this.playerIds = new HashSet<>();
    }
}
