package com.nt.helper.processor;

import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.TableDO;

public interface ITableProcessor {
    void notifyTableAll(TableDO tableDO);

    void startGame(TableDO tableDO, GameDO newGame);
}
