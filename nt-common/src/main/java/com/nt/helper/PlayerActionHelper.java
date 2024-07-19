package com.nt.helper;

import com.google.common.collect.Maps;
import com.nt.common.enums.game.PlayerActionStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.common.enums.game.TableAction;
import com.nt.helper.processor.HoldemPlayerActionProcessor;
import com.nt.helper.processor.IPlayerActionProcessor;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class PlayerActionHelper {
    private Map<RoomType, IPlayerActionProcessor> playerActionProcessorMap = Maps.newHashMap();
    @Resource
    private HoldemPlayerActionProcessor holdemPlayerActionProcessor;
    @Resource
    private PlayerActionRepository playerActionRepository;

    @PostConstruct
    public void initProcessorMap() {
        playerActionProcessorMap.put(RoomType.HOLDEM_NORMAL, holdemPlayerActionProcessor);
    }

    @Transactional(rollbackFor = Throwable.class)
    public void createPlayerAction(GameDO gameDO, PlayerDO playerDO, TableDO tableDO, BigDecimal opAmount,
                                   TableAction tableAction, Integer playerAction) {
        playerActionRepository.save(buildAction(gameDO, playerDO, tableDO, opAmount, tableAction, playerAction));
    }

    public PlayerActionDO buildAction(GameDO gameDO, PlayerDO playerDO, TableDO tableDO, BigDecimal opAmount,
                                      TableAction tableAction, Integer playerAction) {
        // 新增相应action
        PlayerActionDO playerActionDO = new PlayerActionDO();
        playerActionDO.setAdminUserId(playerDO.getAdminUserId());
        playerActionDO.setPlayerId(playerDO.getId());
        playerActionDO.setUserId(playerDO.getUserId());
        playerActionDO.setTableId(playerDO.getTableId());
        playerActionDO.setWalletType(tableDO.getWalletType());
        playerActionDO.setOpChipAmount(opAmount);
        playerActionDO.setRoomType(tableDO.getRoomType());
        playerActionDO.setGameId(gameDO == null ? -1L : gameDO.getId());
        playerActionDO.setStatus(PlayerActionStatus.NEW.getCode());
        playerActionDO.setTableAction(TableAction.GAME.getCode());
        if (Objects.nonNull(tableAction)) {
            playerActionDO.setTableAction(tableAction.getCode());
            if (TableAction.BUY_IN.equals(tableAction)) {
                // 因为是buyIn, 所以计算 beforePlayerChipAmount时，直接用 playerDO的chipAmount - amount
                playerActionDO.setOpChipAmount(opAmount);
                playerActionDO.setBeforePlayerChipAmount(playerDO.getChipAmount().subtract(opAmount));
                playerActionDO.setAfterPlayerChipAmount(playerDO.getChipAmount());
            }
        }

        IPlayerActionProcessor processor = playerActionProcessorMap.get(RoomType.byCode(playerDO.getRoomType()));
        if (Objects.nonNull(playerAction)) {
            if (Objects.nonNull(opAmount)) {
                playerActionDO.setBeforePlayerChipAmount(playerDO.getChipAmount());
                playerActionDO.setAfterPlayerChipAmount(playerDO.getChipAmount().subtract(opAmount));
            }
            playerActionDO.setBizValue(processor.createPlayerActionBO(playerDO, gameDO, playerAction, opAmount));
        }
        playerActionDO.setCreateTime(LocalDateTime.now());
        return playerActionDO;
    }

    public List<PlayerActionDO> listByGameId(Long gameId) {
        return playerActionRepository.listByGameId(gameId);
    }
}
