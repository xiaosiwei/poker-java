package com.nt.components.game.handler;

import com.nt.components.game.handler.impl.action.*;
import com.nt.components.game.handler.impl.incr.HoldemBuyIncrHandler;
import com.nt.components.game.handler.impl.incr.HoldemCloseGame4IncrHandler;
import com.nt.components.game.handler.impl.incr.HoldemSettlementGameIncrHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


@Component
@Slf4j
public class ActionHandlerFactory implements InitializingBean {

    @Resource
    private HoldemActionHandler holdemActionHandler;
    @Resource
    private HoldemBuyIncrHandler holdemBuyIncrHandler;
    @Resource
    private HoldemCloseGameHandler holdemCloseGameHandler;
    @Resource
    private HoldemIncrHandler holdemIncrHandler;
    @Resource
    private HoldemNextStageHandler holdemNextStageHandler;
    @Resource
    private HoldemSettlementGameHandler holdemSettlementGameHandler;
    @Resource
    private HoldemCloseGame4IncrHandler holdemCloseGame4IncrHandler;

    @Resource
    private HoldemSettlementGameIncrHandler holdemSettlementGameIncrHandler;


    public HoldemActionHandler getHoldemActionHandler() {
        return holdemActionHandler;
    }

    public HoldemBuyIncrHandler getHoldemBuyIncrHandler() {
        return holdemBuyIncrHandler;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        //玩家动作action
        holdemActionHandler.nextHandler(holdemCloseGameHandler)
                .nextHandler(holdemIncrHandler)
                .nextHandler(holdemNextStageHandler)
                .nextHandler(holdemSettlementGameHandler);
        //购买保险Action
        holdemBuyIncrHandler.nextHandler(holdemCloseGame4IncrHandler)
                .nextHandler(holdemSettlementGameIncrHandler);
    }
}
