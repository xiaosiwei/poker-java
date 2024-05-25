package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;

import java.util.List;

public interface PlayerActionRepository extends IService<PlayerActionDO> {
    List<PlayerActionDO> listByGameId(Long gameId);

    List<PlayerActionDO> listByStatusAndRoomType(Integer status, Integer roomType);
}
