package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.user.domain.AppUserDO;

import java.util.List;
import java.util.Map;

public interface PlayerRepository extends IService<PlayerDO> {

    PlayerDO getByUserId(Long userId);

    PlayerDO getOrCreate(AppUserDO userDO);

    List<PlayerDO> listOnTableByTableId(Long tableId);

    List<PlayerDO> listAllByTableId(Long tableId);

    List<PlayerDO> listByTableIdAndStatus(Long tableId, Integer status);

    List<PlayerDO> listByTableIdAndStatusList(Long tableId, List<Integer> status);


    long countByStatus(Long tableId, Integer status);

    void updateStatus(List<Long> ids, Integer status);

    Map<Long, List<PlayerDO>> mapByTableIdsAndStatus(List<Long> tableIds, List<Integer> status);

    List<PlayerDO> listByStatus(Integer status);

}
