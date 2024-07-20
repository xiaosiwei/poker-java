package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.game.domain.GamePlayerRelationDO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface GamePlayerRelationRepository extends IService<GamePlayerRelationDO> {
    Integer countByGameId(Long gameId);

    Long countByUserIdAndTime(Long userId, WalletTypeEnum walletType, LocalDateTime start, LocalDateTime end);

    Map<Long, Long> countByGameIds(List<Long> gameIds);

    GamePlayerRelationDO getByPlayerIdAndGameId(Long playerId, Long gameId);

    GamePlayerRelationDO getGamingByPlayerId(Long playerId);

    GamePlayerRelationDO getByUserIdAndGameStatus(Long userId, Integer gameStatus);

    List<GamePlayerRelationDO> listByGameId(Long gameId);

    void updateGameStatus(Long gameId, Integer gameStatus);

}
