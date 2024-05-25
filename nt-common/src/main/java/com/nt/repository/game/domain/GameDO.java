package com.nt.repository.game.domain;

import com.baomidou.mybatisplus.annotation.*;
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
@TableName("nt_game_holdem_game")
public class GameDO extends BaseDO {
    @ApiModelProperty("房间ID (数据库索引ID)")
    private Long roomId;
    @ApiModelProperty("桌子ID")
    private Long tableId;
    /**
     * @see com.nt.common.enums.game.GameStatus
     */
    @ApiModelProperty("游戏状态")
    private Integer status;
    @ApiModelProperty("业务数据")
    private String bizValue;
}
