package com.nt.model.res.Holdem;

import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.model.bo.game.holdem.HoldemCardBO;
import com.nt.repository.game.domain.GameDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


@Data
@ApiModel(value = "HoldemGameResVO", description = "返回游戏信息实体")
public class HoldemGameResVO {
    @ApiModelProperty("房间ID (数据库索引ID)")
    private Long roomId;
    @ApiModelProperty("桌子ID")
    private Long tableId;
    /**
     * @see com.nt.common.enums.game.GameStatus
     */
    @ApiModelProperty("游戏状态")
    private Integer status;
    /**
     * @see HoldemGameStage
     */
    @ApiModelProperty("当前轮次")
    private Integer currentStage;
    /**
     * @see HoldemCardBO
     */
    @ApiModelProperty("池牌")
    private List<HoldemCardBO> communityCards;
    /**
     * @see HoldemCardBO
     */
    @ApiModelProperty("庄家位置")
    private Integer dealerPosition;
    @ApiModelProperty("小盲位")
    private Integer smallBlindPosition;
    @ApiModelProperty("大盲位")
    private Integer bigBlindPosition;
    @ApiModelProperty("奖池金额")
    private BigDecimal pot;
    @ApiModelProperty("赢家playerId")
    private Long winnerPlayerId;
}
