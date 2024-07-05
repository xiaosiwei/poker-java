package com.nt.model.bo.game;

import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.model.bo.game.holdem.HoldemGamePlayerRelationBO;
import com.nt.model.res.BaseActionVO;
import com.nt.model.res.Holdem.HoldemGameStageVO;
import com.nt.model.res.Holdem.HoldemNextActionVO;
import com.nt.repository.game.domain.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/7/5
 **/
@Data
public class ActionHandlerBO {

    private TableDO tableDO;

    private TableRuleDO tableRuleDO;

    private GameDO gameDO;

    private List<HoldemGamePlayerRelationBO> relationList;

    private List<PlayerDO> playerList;

}
