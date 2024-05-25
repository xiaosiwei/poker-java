package com.nt.model.res.Holdem;

import com.nt.model.bo.game.holdem.HoldemCardBO;
import com.nt.repository.game.domain.TableDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "HoldemTableInfoResVO", description = "桌子返回信息实体")
public class HoldemTableInfoResVO extends TableInfoResVO {
    @ApiModelProperty("庄家位置")
    private Integer dealerPosition;
    @ApiModelProperty("小盲位置")
    private Integer smallBlindPosition;
    @ApiModelProperty("大盲位置")
    private Integer bigBlindPosition;
    @ApiModelProperty("房间玩家")
    private List<HoldemPlayerResVO> players;
    @ApiModelProperty("观战玩家")
    private List<HoldemPlayerResVO> viewPlayers;
    @ApiModelProperty("当前游戏实体")
    private HoldemGameResVO gameResVO;
    @ApiModelProperty("游戏规则实体")
    private HoldemTableRuleResVO tableRuleResVO;
    @ApiModelProperty("最新游戏所有玩家动作")
    private List<HoldemPlayerActionResVO> playerActionResVOS;
}
