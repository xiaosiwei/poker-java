package com.nt.model.res.Holdem;

import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "HoldemWssStageMsgVO", description = "WSS消息-轮次翻转消息")
public class HoldemWssStageMsgVO {

    @ApiModelProperty("目标步骤:1=翻牌前、2=翻牌、3=转牌、4=河牌、5=比牌、6=投保")
    private Integer stage;

    @ApiModelProperty("池牌, 前段需要比对已经展示的池牌，判断是否需要动画显示新增的牌")
    private List<Card> communityCards;

}
