package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "HoldemStatPreviewResVO", description = "德州统计-总览")
public class HoldemStatPreviewResVO {

    @ApiModelProperty("总局数-总带入次数")
    private Integer totalBuyIn = 0;

    @ApiModelProperty("场均带入")
    private BigDecimal avgBuyIn = BigDecimal.ZERO;

    @ApiModelProperty("场均战绩-平均带入后战绩")
    private BigDecimal avgWin = BigDecimal.ZERO;

    @ApiModelProperty("总手数-累计游戏次数")
    private Integer totalGame = 0;

    @ApiModelProperty("总手数-累计胜场")
    private Integer winGame = 0;

    @ApiModelProperty("胜率")
    private BigDecimal winRate = BigDecimal.ZERO;

    @ApiModelProperty("加注次数")
    private Integer raiseNum = 0;

    @ApiModelProperty("all-in次数")
    private Integer allInNum = 0;

    @ApiModelProperty("大盲次数")
    private Integer bigBlandTimes = 0;

    @ApiModelProperty("小盲次数")
    private Integer smallBlandTimes = 0;

    @ApiModelProperty("累计盈亏金额")
    private BigDecimal totalWin = BigDecimal.ZERO;


}
