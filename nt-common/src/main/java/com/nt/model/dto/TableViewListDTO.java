package com.nt.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
public class TableViewListDTO {

    @ApiModelProperty("观战用户ID列表")
    private Set<Long> userIds = new HashSet<>();

    @ApiModelProperty("观战玩家ID列表")
    private Set<Long> playerIds = new HashSet<>();

}
