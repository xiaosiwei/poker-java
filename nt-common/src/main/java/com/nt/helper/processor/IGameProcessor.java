package com.nt.helper.processor;

import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.model.res.Holdem.HoldemWssWinnerMsgVO;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.TableDO;

public interface IGameProcessor {
    void startGame(TableDO tableDO, GameDO newGame, HoldemTableRuleResVO tableRuleResVO);

    HoldemWssWinnerMsgVO closeGame(GameDO gameDO);
}
