package com.nt.helper.processor;

import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;

import java.util.List;

public interface IGameProcessor {
    GameDO startGame(TableDO tableDO, HoldemTableRuleResVO tableRuleResVO, List<PlayerDO> playerList);

}
