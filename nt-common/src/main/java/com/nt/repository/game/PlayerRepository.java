package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.PlayerDO;

import java.math.BigDecimal;
import java.util.List;

public interface PlayerRepository extends IService<PlayerDO> {
    List<PlayerDO> listByTableId(Long tableId);

    PlayerDO getByUserIdAndTableId(Long userId, Long tableId);

    List<PlayerDO> listOnlineByTableId(Long tableId);

    List<PlayerDO> listOnlineByGameId(Long gameId);

    List<PlayerDO> listMarkLeaveByGameId(Long gameId);

    List<PlayerDO> listOnTableByTableId(Long tableId);

    List<PlayerDO> listByTableIdAndStatus(Long tableId, Integer status);

    PlayerDO getOneByUserIdAndGameId(Long userId, Long gameId);

    PlayerDO getOneByUserIdAndTableId(Long userId, Long tableId);

    List<PlayerDO> listByGameId(Long gameId);

    boolean addChipAmount(Long playerId, BigDecimal amount);

    boolean subChipAmount(Long playerId, BigDecimal amount);

    int countByStatus(Long tableId, Integer status);
}
