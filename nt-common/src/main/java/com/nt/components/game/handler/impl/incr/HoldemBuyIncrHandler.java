package com.nt.components.game.handler.impl.incr;

import com.nt.common.cache.ActionExpireCache;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.components.game.handler.ActionHandler;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.res.Holdem.HoldemIncrActionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class HoldemBuyIncrHandler extends ActionHandler<HoldemActionHandlerBO> {

    @Resource
    private ActionExpireCache actionExpireCache;

    @Resource
    private WssFacade wssFacade;

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {

        if (!GameStatus.RUNNING.equalByCode(handlerBO.getGameDO().getStatus())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.GAME_NOT_RUNNING);
        }

        if (!IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus())
                || !handlerBO.getGameBO().getIncrPlayerId().equals(handlerBO.getPlayerDO().getId())
                || handlerBO.getGameBO().getIncrAmount().compareTo(handlerBO.getRunningData().getAmount()) < 0
                || handlerBO.getPlayerDO().getChipAmount().compareTo(handlerBO.getRunningData().getAmount()) < 0) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
        }
        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        handlerBO.getGameBO().setIncrStatus(handlerBO.getRunningData().getIncrStatus());
        handlerBO.getGameBO().setIncrAmount(handlerBO.getRunningData().getAmount());
        //更新玩家可用余额
        handlerBO.getPlayerDO().setChipAmount(handlerBO.getPlayerDO().getChipAmount().subtract(handlerBO.getRunningData().getAmount()));

        HoldemIncrActionVO incrAct = new HoldemIncrActionVO();
        incrAct.setIncrStatus(handlerBO.getGameBO().getIncrStatus());
        incrAct.setSeatNo(handlerBO.getPlayerBO().getSeatNo());
        incrAct.setPlayerId(handlerBO.getPlayerDO().getId());
        handlerBO.getRunningData().getWssVO().setIncrAct(incrAct);
        //删除超时缓存
        actionExpireCache.remove(PlayerExpireAction.NO_INCR, handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId());
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {
        gamingDataService.refreshCache(handlerBO);
        if (null != handlerBO.getRunningData().getWssVO() && CollectionUtils.isNotEmpty(handlerBO.getPlayerList())) {
            // 发送基础消息
            wssFacade.send4HoldemByTableId(handlerBO.getTableDO().getId(), handlerBO.getRunningData().getWssVO());
        }
    }

}
