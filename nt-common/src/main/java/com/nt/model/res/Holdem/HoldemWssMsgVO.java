package com.nt.model.res.Holdem;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "HoldemWssMsgVO", description = "WSS消息")
public class HoldemWssMsgVO {

    @ApiModelProperty("消息类型，不同类型使用不同的动作对象：10=tableAct, 20=gameAct, 30=stageAct")
    private Integer msgType;

    @ApiModelProperty("对局游戏动作")
    private HoldemWssGameActionMsgVO gameAct;

    @ApiModelProperty("桌子动作")
    private HoldemTableActionMsgVO tableAct;

    @ApiModelProperty("轮次翻转")
    private HoldemWssStageMsgVO stageAct;

    @ApiModelProperty("序列号，假设：前段已经获取到的序列号为N, 1：N >=msgSerialNo 则忽略消息，N < msgSerialNo-1则游戏页面刷新，N=msgSerialNo-1则渲染动画")
    private Long msgSerialNo;

    @ApiModelProperty("下一个动作信息")
    private HoldemNextActionVO nextAct;

}
