package com.nt.helper.processor;

import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;

import java.util.List;

public interface IGameProcessor {
    void startGame(TableDO tableDO, HoldemTableRuleResVO tableRuleResVO, List<PlayerDO> playerList);

}
