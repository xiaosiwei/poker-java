package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;

import java.util.List;

public interface GameRepository extends IService<GameDO> {
    boolean updateStatus(Long id, Integer oldStatus, Integer newStatus);

}
