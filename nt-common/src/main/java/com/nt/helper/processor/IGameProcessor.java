package com.nt.helper.processor;

import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.req.beehive.SendMessageReqVO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.model.res.Holdem.HoldemWssWinnerMsgVO;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.TableDO;

public interface IGameProcessor {
    HoldemWssMsgVO startGame(TableDO tableDO, GameDO newGame, HoldemTableRuleResVO tableRuleResVO);

    GameSettlementBO doSettlement(GameDO gameDO);
}
