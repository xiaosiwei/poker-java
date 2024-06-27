package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.GamePlayerRelationDO;

import java.time.LocalDateTime;

public interface GamePlayerRelationRepository extends IService<GamePlayerRelationDO> {
    Integer countByGameId(Long gameId);

    Long countByUserIdAndTime(Long userId, WalletTypeEnum walletType, LocalDateTime start, LocalDateTime end);
}
