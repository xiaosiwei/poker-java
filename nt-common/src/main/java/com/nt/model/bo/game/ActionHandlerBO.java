package com.nt.model.bo.game;

import com.nt.repository.game.domain.*;
import lombok.Data;

import java.util.ArrayList;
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

    private List<GamePlayerRelationDO> relationList;

    private List<PlayerDO> playerList;

    private List<PlayerActionDO> actionList = new ArrayList<>();

}
