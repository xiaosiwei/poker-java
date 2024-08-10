package com.nt.model.res.admin;

import com.nt.repository.game.domain.GameDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemGameListResVO", description = "游戏记录列表返回实体")
public class AdminHoldemGameListResVO extends GameDO {
    @ApiModelProperty("房号")
    private Integer tableNo;
    @ApiModelProperty("桌子类型")
    private Integer tableType;
    @ApiModelProperty("本桌游戏规模")
    private Integer tableScale;
    @ApiModelProperty("小盲金额")
    private BigDecimal smallBlindAmount;
    @ApiModelProperty("大盲金额")
    private BigDecimal bigBlindAmount;
    @ApiModelProperty("枪口金额")
    private BigDecimal gunAmount;
    @ApiModelProperty("前注")
    private BigDecimal ante;
    @ApiModelProperty("参与人数")
    private Long playerNum;
    @ApiModelProperty("下注总金额")
    private BigDecimal pot;
    @ApiModelProperty("保险总金额")
    private BigDecimal totalInsuranceAmount;
}
