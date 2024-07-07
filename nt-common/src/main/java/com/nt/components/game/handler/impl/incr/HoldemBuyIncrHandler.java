package com.nt.components.game.handler.impl.incr;

import com.nt.common.cache.ActionExpireCache;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.components.game.handler.impl.action.HoldemActionHandler;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.res.Holdem.HoldemIncrActionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Component
@Slf4j
public class HoldemBuyIncrHandler extends HoldemActionHandler {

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
                || !handlerBO.getGameBO().getIncrPlayerId().equals(handlerBO.getPlayerDO().getId())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
        }

        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {
        handlerBO.getGameBO().setIncrStatus(handlerBO.getRunningData().getIncrStatus());

        BigDecimal incrAmount = handlerBO.getRunningData().getAmount();
        incrAmount = incrAmount == null ? handlerBO.getGameBO().getIncrAmount() : incrAmount;

        if (IncrStatus.DONE.equalByCode(handlerBO.getRunningData().getIncrStatus())) {
            //1.可用带入不足，自动放弃保险
            //2.保险超过当前保险限制金额，自动放弃保险
            if (incrAmount.compareTo(handlerBO.getPlayerDO().getChipAmount()) > 0
                    || incrAmount.compareTo(handlerBO.getGameBO().getIncrAmount()) > 0) {
                handlerBO.getGameBO().setIncrStatus(IncrStatus.GIVE_UP.getCode());
            } else {
                handlerBO.getGameBO().setIncrAmount(incrAmount);
            }
            //更新玩家可用余额
            handlerBO.getPlayerDO().setChipAmount(handlerBO.getPlayerDO().getChipAmount().subtract(incrAmount));
        }

        HoldemIncrActionVO incrAct = new HoldemIncrActionVO();
        incrAct.setIncrStatus(handlerBO.getGameBO().getIncrStatus());
        incrAct.setSeatNo(handlerBO.getRelationDO().getSeatNo());
        incrAct.setPlayerId(handlerBO.getPlayerDO().getId());
        handlerBO.getRunningData().getWssVO().setIncrAct(incrAct);
        //删除超时缓存
        actionExpireCache.remove(PlayerExpireAction.NO_INCR, handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId());
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {
        //游戏结算
        if (GameStatus.CLOSE.equalByCode(handlerBO.getGameDO().getStatus())) {
            this.doSettlement(handlerBO);
        } else {
            throw new RuntimeException("惊天大BUG -> 都买完保险了，还不结束游戏!!!!!!!!!");
        }
        if (null != handlerBO.getRunningData().getWssVO() && CollectionUtils.isNotEmpty(handlerBO.getPlayerList())) {
            // 发送基础消息
            wssFacade.send4HoldemByTableId(handlerBO.getTableDO().getId(), handlerBO.getRunningData().getWssVO());
        }
    }

}
