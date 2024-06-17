package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface GameRepository extends IService<GameDO> {
    boolean updateStatus(Long id, Integer oldStatus, Integer newStatus);

    Long countByTime(Long adminUserId, Long userId, WalletTypeEnum walletType, LocalDateTime start, LocalDateTime end);
}
