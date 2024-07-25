package com.nt.model.res.admin;

import com.nt.model.bo.game.Card;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminHoldemGamePlayerActionListResVO", description = "游戏详情玩家动作列表返回实体")
public class AdminHoldemGamePlayerActionListResVO {
    @ApiModelProperty("玩家TelegramID")
    private Long telegramUserId;
    @ApiModelProperty("玩家昵称")
    private String name = "";
    @ApiModelProperty("玩家头像")
    private String avatar = "";
    @ApiModelProperty("操作注额")
    private BigDecimal opChipAmount;
    @ApiModelProperty("动作类型")
    private Integer playerAction;
    @ApiModelProperty("游戏轮次")
    private Integer gameStage;
    @ApiModelProperty("持卡")
    private List<Card> holdCards;
    @ApiModelProperty("动作时间")
    private LocalDateTime actionTime;
}
