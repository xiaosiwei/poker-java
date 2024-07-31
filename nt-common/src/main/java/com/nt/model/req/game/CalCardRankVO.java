package com.nt.model.req.game;

import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CalCardRankVO", description = "计算牌型请求")
public class CalCardRankVO {

    @ApiModelProperty("手牌")
    private List<Card> handCards;

    @ApiModelProperty("公牌")
    private List<Card> communityCards;

}
