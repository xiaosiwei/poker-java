package com.nt.helper;

import com.google.common.collect.Maps;
import com.nt.common.enums.game.PlayerActionStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.common.enums.game.TableAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.processor.HoldemPlayerActionProcessor;
import com.nt.helper.processor.IPlayerActionProcessor;
import com.nt.model.bo.game.AbstractPlayerActionBO;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.AssertUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;

@Component
public class PlayerActionHelper {
    private Map<RoomType, IPlayerActionProcessor> playerActionProcessorMap = Maps.newHashMap();
    @Resource
    private HoldemPlayerActionProcessor holdemPlayerActionProcessor;
    @Resource
    private PlayerActionRepository playerActionRepository;
    @Resource
    private PlayerRepository playerRepository;

    @PostConstruct
    public void initProcessorMap() {
        playerActionProcessorMap.put(RoomType.HOLDEM, holdemPlayerActionProcessor);
    }

    @Transactional(rollbackFor = Throwable.class)
    public void newAction(Long playerId, TableAction tableAction,
                          BigDecimal opAmount, AbstractPlayerActionBO playerActionBO) {
        PlayerActionDO playerActionDO = null;
        if (TableAction.BUY_IN.equals(tableAction)) {
            playerActionDO = buyIn(playerId, opAmount);
        }

        AssertUtils.notNull(playerActionBO, IResponseStatusMsg.APIEnum.PLAYER_ACTION_CREATE_ERROR);
        playerActionRepository.save(playerActionDO);
    }

    private PlayerActionDO buyIn(Long playerId, BigDecimal amount) {
        PlayerActionDO playerActionDO = new PlayerActionDO();

        PlayerDO playerDO = playerRepository.getById(playerId);
        playerActionDO.setUserId(playerDO.getUserId());
        playerActionDO.setPlayerId(playerDO.getId());
        playerActionDO.setTableAction(TableAction.BUY_IN.getCode());
        playerActionDO.setGameId(playerDO.getGameId());
        playerActionDO.setRoomType(playerDO.getRoomType());
        playerActionDO.setTableId(playerDO.getTableId());
        playerActionDO.setBizValue(null);                   // 买入时没有相应的业务数据
        playerActionDO.setStatus(PlayerActionStatus.NEW.getCode());

        // amount相关
        // 因为是buyIn, 所以计算 beforePlayerChipAmount时，直接用 playerDO的chipAmount - amount
        playerActionDO.setOpChipAmount(amount);
        playerActionDO.setBeforePlayerChipAmount(playerDO.getChipAmount().subtract(amount));
        playerActionDO.setAfterPlayerChipAmount(playerDO.getChipAmount());

        return playerActionDO;
    }
}
