package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_game_player_relation")
public class GamePlayerRelationDO extends BaseDO {
    @ApiModelProperty("桌子ID")
    private Long tableId;

    @ApiModelProperty("游戏ID")
    private Long gameId;

    @ApiModelProperty("playerId")
    private Long playerId;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("钱包类型")
    private Integer walletType;
}
