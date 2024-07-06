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

    void initCache(Long gameId);

    void refreshCache(ActionHandlerBO handlerBO);

    void refreshCache(HoldemActionHandlerBO handlerBO);

}
