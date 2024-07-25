package com.nt.model.res.admin;

import com.google.common.collect.Lists;
import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.annotation.Resource;
import java.util.List;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemGameDetailResVO", description = "后台德州游戏详情")
public class AdminHoldemGameDetailResVO {
    @ApiModelProperty("池牌")
    private List<Card> communityCards = Lists.newArrayList();
    @ApiModelProperty("玩家详情列表")
    private List<AdminHoldemGamePlayerListResVO> players = Lists.newArrayList();
    @ApiModelProperty("玩家动作详情列表")
    private List<AdminHoldemGamePlayerActionListResVO> playerActions = Lists.newArrayList();
}
