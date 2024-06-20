package com.nt.helper.processor;

import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.TableDO;

public interface ITableProcessor {
    void startGame(TableDO tableDO, HoldemPlayerReadyDTO readyDTO);
}
