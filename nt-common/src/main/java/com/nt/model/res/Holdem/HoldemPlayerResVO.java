package com.nt.model.res.Holdem;

import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.JacksonUtils;
import com.nt.utils.PokerHand;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "HoldemPlayerResVO", description = "返回玩家信息实体")
public class HoldemPlayerResVO {
    @ApiModelProperty("玩家ID")
    private Long id;

    @ApiModelProperty("玩家性别：1=男，2=女")
    private Integer sex;

    @ApiModelProperty("玩家用户头像")
    private String avatar;

    @ApiModelProperty("玩家用户名称")
    private String name;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("当前游戏ID索引")
    private Long gameId;

    @ApiModelProperty("游戏类型")
    private Integer roomType;

    @ApiModelProperty("用户入池可用额度")
    private BigDecimal chipAmount;

    @ApiModelProperty("是否弃权 0:没弃权；1:弃权")
    private Integer folded;

    @ApiModelProperty("是否ALL-IN")
    private Integer hasAllIn;

    @ApiModelProperty("持卡")
    private List<Card> holdCards;

    @ApiModelProperty("最佳持卡")
    private PokerHand pokerHand;

//    @ApiModelProperty("持卡牌型")
//    private PokerHand.HandRank handRank;

    @ApiModelProperty("持卡数: 如果holdCards为空，但此字段值为2，则给展示2张")
    private Integer holdCardNum;

    @ApiModelProperty("当前总注额")
    private BigDecimal currentBet;

    @ApiModelProperty("座位号")
    private Integer seatNo;
    /**
     * @see PlayerStatus
     */
    @ApiModelProperty("玩家状态")
    private Integer status;

    @ApiModelProperty("保位离场动作尝试时间戳，只有act=5时有值")
    private Long standUpExpireMills;

    public HoldemPlayerResVO(PlayerDO playerDO, GamePlayerRelationDO relationDO) {
        this.setId(playerDO.getId());
        this.setSex(playerDO.getSex());
        this.setAvatar(playerDO.getAvatar());
        this.setName(playerDO.getName());
        this.setUserId(playerDO.getUserId());
        this.setRoomType(playerDO.getRoomType());
        this.setChipAmount(playerDO.getChipAmount());
        this.setSeatNo(playerDO.getSeatNo());
        this.setStatus(playerDO.getStatus());
        this.setHasAllIn(0);
        this.setFolded(0);
        this.setHoldCardNum(0);
        if (null != relationDO) {
            HoldemGamePlayerBO playerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);
            this.setFolded(BizPlayerStatus.FOLD.equalByCode(relationDO.getBizPlayerStatus()) ? 1 : 0);
            this.setHasAllIn(BizPlayerStatus.ALL_IN.equalByCode(relationDO.getBizPlayerStatus()) ? 1 : 0);
            this.setHoldCards(playerBO.getHoldCards());
            this.setHoldCardNum(playerBO.getHoldCards() == null ? 0 : playerBO.getHoldCards().size());
            this.setCurrentBet(playerBO.getCurrentBet());
            this.setGameId(relationDO.getGameId());
            this.setFolded(BizPlayerStatus.FOLD.equalByCode(relationDO.getBizPlayerStatus()) ? 1 : 0);
            this.setHasAllIn(BizPlayerStatus.ALL_IN.equalByCode(relationDO.getBizPlayerStatus()) ? 1 : 0);
        }
    }
}
