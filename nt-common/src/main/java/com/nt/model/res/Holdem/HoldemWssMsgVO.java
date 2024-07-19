package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel(value = "HoldemWssMsgVO", description = "WSS消息,处理顺序：gameAct > tableActList > stageAct > winAct > nextAct")
public class HoldemWssMsgVO {

    @ApiModelProperty("开始游戏，若为true，则前端直接刷新页面进行初始化数据")
    private Boolean startGame;

    @ApiModelProperty("对局游戏动作")
    private HoldemWssGameActionMsgVO gameAct;

    @ApiModelProperty("带入提醒消息")
    private HoldemWssBuyInMsgVO buyInAct;

    @ApiModelProperty("桌子动作列表")
    private List<HoldemTableActionMsgVO> tableActList = new ArrayList<>();

    @ApiModelProperty("轮次翻转")
    private HoldemWssStageMsgVO stageAct;

    @ApiModelProperty("胜利者消息，只有游戏结束时才会出现")
    private HoldemWssWinnerMsgVO winAct;

    @ApiModelProperty("保险动作信息")
    private HoldemIncrActionVO incrAct;

    @ApiModelProperty("下一个动作信息")
    private HoldemNextActionVO nextAct;

    @ApiModelProperty("需要加入新的游戏")
    private FastJoinNewGameInVO joinNewGame;

}
