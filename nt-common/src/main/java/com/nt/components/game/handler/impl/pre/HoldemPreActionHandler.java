package com.nt.components.game.handler.impl.pre;

import com.nt.components.game.handler.impl.action.HoldemActionHandler;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class HoldemPreActionHandler extends HoldemActionHandler {

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {
        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        super.handleAction(handlerBO);
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {
        gamingDataService.refresh(handlerBO, false);
    }


}
