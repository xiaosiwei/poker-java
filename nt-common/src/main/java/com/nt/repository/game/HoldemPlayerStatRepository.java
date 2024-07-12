package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.holdem.HoldemPlayerStatDO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface HoldemPlayerStatRepository extends IService<HoldemPlayerStatDO> {

    List<HoldemPlayerStatDO> listByUserId(Long userId, Integer walletType, LocalDate minStatDay);


    void saveGameCountStat(Long adminUserId, Long tableId, Long playerId, Long userId, Integer walletType, Integer addGameCount, Integer addWin);

    void saveBuyInOutStat(Long adminUserId, Long tableId, Long playerId, Long userId, Integer walletType, BigDecimal addBuyIn, BigDecimal addBuyOut);

    void saveGameActStat(Long adminUserId, Long tableId, Long playerId, Long userId, Integer walletType, Integer addSmallBind,
                         Integer addBigBind, Integer allInNum, Integer raiseNum);
    HoldemPlayerStatDO getByPlayer(Long adminUserId, Long tableId, Long playerId, Long userId, Integer walletType);

}
