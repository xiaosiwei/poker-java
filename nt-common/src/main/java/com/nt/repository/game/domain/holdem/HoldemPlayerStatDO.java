package com.nt.repository.game.domain.holdem;

import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("nt_game_holdem_player_stat")
public class HoldemPlayerStatDO extends BaseDO {

    @ApiModelProperty("玩家ID")
    private Long playerId;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("桌子ID")
    private Long tableId;

    @ApiModelProperty("钱包类型")
    private Integer walletType;

    @ApiModelProperty("游戏总局数")
    private Integer totalGameNum;

    @ApiModelProperty("带入金额")
    private BigDecimal buyInAmount;

    @ApiModelProperty("带出金额")
    private BigDecimal buyOutAmount;

    @ApiModelProperty("小盲次数")
    private Integer smallBlandTimes;

    @ApiModelProperty("大盲次数")
    private Integer bigBlandTimes;

    @ApiModelProperty("状态：0=进行中，1=完成")
    private Integer status;

}
