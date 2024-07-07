package com.nt.repository.game.domain;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.repository.base.BaseDO;
import com.nt.utils.HexUtils;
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

    @ApiModelProperty("座位号")
    private Integer seatNo;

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

    @ApiModelProperty("房间类型")
    private Integer roomType;

    public GamePlayerRelationDO(TableDO tableDO, PlayerDO playerDO, HoldemGameBO gameBO) {
        this.setAdminUserId(playerDO.getAdminUserId());
        this.playerId = playerDO.getId();
        this.roomType = tableDO.getRoomType();
        this.userId = playerDO.getUserId();
        this.tableId = tableDO.getId();
        this.walletType = tableDO.getWalletType();
        this.bizPlayerStatus = BizPlayerStatus.GAMING.getCode();
        this.seatNo = playerDO.getSeatNo();
        HoldemGamePlayerBO playerBO = new HoldemGamePlayerBO();
        //获取手牌
        playerBO.getHoldCards().add(gameBO.getDeck().remove(0));
        playerBO.getHoldCards().add(gameBO.getDeck().remove(0));
        this.bizValue = JSON.toJSONString(playerBO);
    }

    public String toSimpleString() {
        return "GamePlayerRelationDO{" +
                ", gameStatus=" + gameStatus +
                ", bizPlayerStatus=" + bizPlayerStatus +
                ", bizValue='" + bizValue + '\'' +
                '}';
    }

    public boolean hasChanged() {
        return !HexUtils.md5Hex(this.toSimpleString()).equals(getDataMd5());
    }
}
