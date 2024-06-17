package com.nt.helper.processor;

import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.req.beehive.SendMessageReqVO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.model.res.Holdem.HoldemWssWinnerMsgVO;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;

import java.util.List;

public interface IGameProcessor {
    HoldemWssMsgVO startGame(TableDO tableDO, HoldemTableRuleResVO tableRuleResVO, List<PlayerDO> playerList);

    GameSettlementBO doSettlement(GameDO gameDO);
}
