package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.user.domain.AppUserDO;

import java.math.BigDecimal;
import java.util.List;

public interface PlayerRepository extends IService<PlayerDO> {

    PlayerDO getByUserId(Long userId);

    PlayerDO getOrCreate(AppUserDO userDO);

    boolean addChipAmount(Long playerId, BigDecimal amount);

    boolean subChipAmount(Long playerId, BigDecimal amount);

    List<PlayerDO> listOnTableByTableId(Long tableId);

    List<PlayerDO> listAllByTableId(Long tableId);

    List<PlayerDO> listByTableIdAndStatus(Long tableId, Integer status);

    List<PlayerDO> listByTableIdAndStatusList(Long tableId, List<Integer> status);


    long countByStatus(Long tableId, Integer status);

    void updateStatus(List<Long> ids, Integer status);

    List<PlayerDO> listMarkLeaveByTableId(Long tableId);

}
