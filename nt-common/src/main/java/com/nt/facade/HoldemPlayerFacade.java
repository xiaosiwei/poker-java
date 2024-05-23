package com.nt.facade;

import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppUserService;
import com.nt.service.GameHoldemService;
import com.nt.utils.AssertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class HoldemPlayerFacade {
    @Resource
    private GameHoldemService holdemService;
    @Resource
    private AppUserService userService;

    @Transactional(rollbackFor = Throwable.class)
    public PlayerDO roomPlayerInit(Long userId, TableDO tableDO, BigDecimal buyInAmount) {
        // 获得该房间所有 player情况 (暂时先连观战的一起，等到要优化的时候已经要跑路了)
        List<PlayerDO> existPlayers = holdemService.getPlayersByRoomId(tableDO.getId());
        // 筛选出已入场玩家 (桌上的)
        List<PlayerDO> buyInPlayers = existPlayers.stream().filter(
                o -> PlayerStatus.statusCodeOnTable().contains(o.getStatus())
        ).collect(Collectors.toList());

        // 计算座位号
        Integer seatNo = calcNextSeatNo(buyInPlayers);
        AssertUtils.notNull(seatNo, IResponseStatusMsg.APIEnum.HOLDEM_PLAYER_INIT_ERROR);

        // 获得用户相关信息
        AppUserDO userDO = userService.getById(userId);

        PlayerDO playerDO = new PlayerDO();
        // 用户基本信息
        playerDO.setUserId(userDO.getId());
        // 房间基本信息
        playerDO.setRoomId(tableDO.getId());
        playerDO.setRoomGameRound(tableDO.getRoomGameRound() + 1);
        playerDO.setGameId(null);
        playerDO.setChipAmount(buyInAmount);
        playerDO.setTotalChipAmount(buyInAmount);
        playerDO.setSeatNo(seatNo);
        playerDO.setStatus(PlayerStatus.SIT_DOWN.getCode());

        AssertUtils.isTrue(holdemService.savePlayer(playerDO), IResponseStatusMsg.APIEnum.HOLDEM_PLAYER_INIT_ERROR);
        return playerDO;
    }

    // 根据已在线玩家，计算出座位号
    private Integer calcNextSeatNo(List<PlayerDO> buyInPlayers) {
        if (CollectionUtils.isEmpty(buyInPlayers)) {
            return 1;
        }

        List<Integer> existNos = Lists.transform(buyInPlayers, PlayerDO::getSeatNo);
        for (int i = 1; i <= 8;i++) {
            if (!existNos.contains(i)) {
                return i;
            }
        }
        return null;
    }
}
