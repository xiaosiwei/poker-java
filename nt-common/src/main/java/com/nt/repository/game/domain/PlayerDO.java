package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_game_player")
public class PlayerDO extends BaseDO {
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("用户头像")
    private String avatar;
    @ApiModelProperty("用户昵称 (tg名)")
    private String name;
    /**
     * 只有房间进行到该场次，玩家才能正常游戏，否则就是等待状态
     */
    @ApiModelProperty("房间ID")
    private Long roomId;
    @ApiModelProperty("房间类型")
    private Integer roomType;
    @ApiModelProperty("桌子ID")
    private Long tableId;
    @ApiModelProperty("游戏ID索引")
    private Long gameId;
    @ApiModelProperty("参加的本桌游戏场次")
    private Integer tableGameRound;
    @ApiModelProperty("用户入池可用额度")
    private BigDecimal chipAmount = BigDecimal.ZERO;
    @ApiModelProperty("用户入池总额度")
    private BigDecimal totalChipAmount = BigDecimal.ZERO;
    @ApiModelProperty("座位号")
    private Integer seatNo;
    /**
     * @see PlayerStatus
     */
    @ApiModelProperty("玩家状态")
    private Integer status;
    @ApiModelProperty("业务数据")
    private String bizValue;
}
