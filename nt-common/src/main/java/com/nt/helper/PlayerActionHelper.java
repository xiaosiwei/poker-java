package com.nt.helper;

import com.google.common.collect.Maps;
import com.nt.common.enums.game.PlayerActionStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.common.enums.game.TableAction;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.processor.HoldemPlayerActionProcessor;
import com.nt.helper.processor.IPlayerActionProcessor;
import com.nt.model.bo.game.AbstractPlayerActionBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

@Component
public class PlayerActionHelper {
    private Map<RoomType, IPlayerActionProcessor> playerActionProcessorMap = Maps.newHashMap();
    @Resource
    private HoldemPlayerActionProcessor holdemPlayerActionProcessor;
    @Resource
    private PlayerActionRepository playerActionRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private GameRepository gameRepository;

    @PostConstruct
    public void initProcessorMap() {
        playerActionProcessorMap.put(RoomType.HOLDEM, holdemPlayerActionProcessor);
    }

    @Transactional(rollbackFor = Throwable.class)
    public void createPlayerAction(Long adminUserId, Long playerId, Integer walletType, BigDecimal opAmount,
                                    TableAction tableAction, Integer playerAction) {
        PlayerDO playerDO = playerRepository.getById(playerId);
        // 新增相应action
        PlayerActionDO playerActionDO = new PlayerActionDO();
        playerActionDO.setAdminUserId(adminUserId);
        playerActionDO.setPlayerId(playerDO.getId());
        playerActionDO.setTableId(playerDO.getTableId());
        playerActionDO.setWalletType(walletType);
        playerActionDO.setOpChipAmount(opAmount);
        playerActionDO.setStatus(PlayerActionStatus.NEW.getCode());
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
            GameDO gameDO = gameRepository.getById(playerDO.getGameId());
            playerActionDO.setBizValue(processor.createPlayerActionBO(playerDO, gameDO, playerAction, opAmount));
        }

        playerActionRepository.save(playerActionDO);
    }
}
