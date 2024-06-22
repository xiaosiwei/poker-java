package com.nt.helper;

import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.helper.processor.IPlayerProcessor;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.user.domain.AppUserDO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class PlayerHelper {
    private final Map<RoomType, IPlayerProcessor> processorMap = new HashMap<>();
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;
    @Resource
    private PlayerRepository playerRepository;

    @PostConstruct
    public void initProcessorMap() {
        processorMap.put(RoomType.HOLDEM, holdemPlayerProcessor);
    }

    @Transactional(rollbackFor = Throwable.class)
    public PlayerDO initPlayer(AppUserDO userDO, TableDO tableDO, BigDecimal buyInAmount) {
        return this.initPlayer(userDO, tableDO, buyInAmount, false);
    }

    public PlayerDO initPlayer(AppUserDO userDO, TableDO tableDO, BigDecimal buyInAmount, Boolean isView) {
        RoomType roomType = RoomType.byCode(tableDO.getRoomType());
        // 先初始化通用参数
        PlayerDO playerDO = playerRepository.getByUserIdAndTableId(userDO.getId(), tableDO.getId());
        if (Objects.isNull(playerDO)) {
            // 如果没有就创建一个
            playerDO = new PlayerDO();
            playerDO.setUserId(userDO.getId());
            playerDO.setAdminUserId(userDO.getAdminUserId());
        }
        if (isView) {
            playerDO.setStatus(PlayerStatus.VIEW.getCode());
            playerDO.setGameId(-1L);
            playerDO.setChipAmount(BigDecimal.ZERO);
            playerDO.setTotalChipAmount(BigDecimal.ZERO);
            playerDO.setTableGameRound(tableDO.getGameRound());
        } else {
            playerDO.setStatus(PlayerStatus.SIT_DOWN.getCode());
            playerDO.setGameId(-1L);
            playerDO.setChipAmount(buyInAmount.add(playerDO.getChipAmount()));
            playerDO.setTotalChipAmount(buyInAmount.add(playerDO.getTotalChipAmount()));
            playerDO.setTableGameRound(tableDO.getGameRound());
            // 计算座位号
            List<PlayerDO> buyInPlayers = playerRepository.listOnTableByTableId(tableDO.getId());
            playerDO.setSeatNo(calcNextSeatNo(buyInPlayers));
        }
        IPlayerProcessor playerProcessor = processorMap.get(roomType);
        playerDO = playerProcessor.initBizValue(playerDO, tableDO);
        playerRepository.saveOrUpdate(playerDO);
        return playerDO;
    }

    private Integer calcNextSeatNo(List<PlayerDO> buyInPlayers) {
        if (CollectionUtils.isEmpty(buyInPlayers)) {
            return 1;
        }

        List<Integer> existNos = Lists.transform(buyInPlayers, PlayerDO::getSeatNo);
        for (int i = 1; i <= 8; i++) {
            if (!existNos.contains(i)) {
                return i;
            }
        }
        return null;
    }
}
