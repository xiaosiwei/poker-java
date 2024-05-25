package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.RoomDO;

import java.util.List;

public interface PlayerRepository extends IService<PlayerDO> {
    PlayerDO getByUserId(Long userId);

    List<PlayerDO> listByTableId(Long tableId);
}
