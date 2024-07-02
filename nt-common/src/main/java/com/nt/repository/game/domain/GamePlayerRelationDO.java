package com.nt.repository.game.domain;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.model.bo.game.holdem.HoldemPlayerBO;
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

    @ApiModelProperty("游戏状态:进行中、已结束")
    private Integer gameStatus;

    @ApiModelProperty("玩家业务状态：对局中，已ALL-IN, 已FOLD")
    private Integer bizPlayerStatus;

    @ApiModelProperty("业务数据，不同的游戏业务数据不同，根据roomType来区分序列化的对象")
    private String bizValue;

    public GamePlayerRelationDO(PlayerDO playerDO, GameDO gameDO) {
        this.setAdminUserId(playerDO.getAdminUserId());
        this.playerId = playerDO.getId();
        this.userId = playerDO.getUserId();
        this.tableId = gameDO.getTableId();
        this.gameId = gameDO.getId();
        this.walletType = gameDO.getWalletType();
        this.gameStatus = gameDO.getStatus();
        this.bizPlayerStatus = BizPlayerStatus.GAMING.getCode();
        this.bizValue = JSON.toJSONString(new HoldemPlayerBO());
    }
}
