package com.nt.service;

import com.nt.model.bo.game.ActionHandlerBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;

/**
 * @Author tutu
 * @Date 2024/7/6
 **/
public interface GamingDataService {

    HoldemActionHandlerBO getHoldemByGameId(Long gameId, Long playerId);

    ActionHandlerBO getByGameId(Long gameId);

    ActionHandlerBO getFromDB(Long gameId);

    Boolean isUseCache();

    void refresh(ActionHandlerBO handlerBO);

    void refresh(HoldemActionHandlerBO handlerBO);

    void refresh(ActionHandlerBO handlerBO, Boolean dbRefresh);

    void refresh(HoldemActionHandlerBO handlerBO, Boolean dbRefresh);

}
