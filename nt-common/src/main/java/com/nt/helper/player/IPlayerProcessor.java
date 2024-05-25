package com.nt.helper.player;

import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;

public interface IPlayerProcessor {
    PlayerDO initBizValue(PlayerDO playerDO, TableDO tableDO);
}
