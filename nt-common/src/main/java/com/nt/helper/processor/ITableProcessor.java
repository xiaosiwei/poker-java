package com.nt.helper.processor;

import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;

import java.util.List;

public interface ITableProcessor {
    void startGame(TableDO tableDO, List<PlayerDO> playerList);
}
