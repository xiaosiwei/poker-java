package com.nt.components.game.handler.impl.pre;

import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.components.game.handler.impl.action.HoldemActionHandler;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.res.Holdem.HoldemGameStageVO;
import com.nt.repository.game.domain.PlayerDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
        if (null != handlerBO.getRunningData().getWssVO() && CollectionUtils.isNotEmpty(handlerBO.getPlayerList())) {
            HoldemGameStageVO stageVO = handlerBO.getRunningData().getWssVO();
            if (null != stageVO.getNextAct()) {
                //保存动作超时缓存
                log.info("expire act -> save action expire cache for game, gameId={}", handlerBO.getGameDO().getId());
                actionExpireCache.add(PlayerExpireAction.FOLD, handlerBO.getGameDO().getId(),
                        stageVO.getNextAct().getPlayerId(), handlerBO.getGameBO().getCurActionId(),
                        stageVO.getNextAct().getExpireMills());
            }
        }
    }


}
