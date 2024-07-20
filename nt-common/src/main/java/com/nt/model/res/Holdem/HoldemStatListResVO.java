package com.nt.model.res.Holdem;

import com.nt.common.enums.game.TableScale;
import com.nt.common.enums.game.holdem.TableType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "HoldemStatListResVO", description = "德州统计-战绩")
public class HoldemStatListResVO {

    @ApiModelProperty("房间类型，当前固定为1")
    private Integer roomType = 1;

    @ApiModelProperty("桌号")
    private String roomName = "德州扑克";

    /**
     * @see TableScale
     */
    @ApiModelProperty("游戏规模类型")
    private Integer gameScale;

    @ApiModelProperty("钱包类型")
    private Integer walletType;

    @ApiModelProperty("桌号")
    private Integer tableNo;

    @ApiModelProperty("小盲金额")
    private BigDecimal smallBlindAmount;

    @ApiModelProperty("大盲金额")
    private BigDecimal bigBlindAmount;

    @ApiModelProperty("前注")
    private BigDecimal ante;

    @ApiModelProperty("总玩家数量")
    private Integer totalPlayerNum;

    @ApiModelProperty("输赢金额")
    private BigDecimal winAmount;

    /**
     * @see TableType
     */
    @ApiModelProperty("桌子类型")
    private Integer tableType;

}
