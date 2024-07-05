package com.nt.components.game.handler;

import com.nt.model.bo.game.ActionHandlerBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * @Author tutu
 * @Date 2024/7/5
 **/
@Slf4j
public abstract class ActionHandler<T extends ActionHandlerBO> {

    private ActionHandler<T> nextHandler;

    public ActionHandler<T> setNext(ActionHandler<T> nextHandler) {
        this.nextHandler = nextHandler;
        return nextHandler;
    }

    public void doHandler(T handlerBO){

        boolean ht = this.preHandler(handlerBO);

        if (ht) {
            this.handleAction(handlerBO);
        }

        if (this.nextHandler != null) {
            this.nextHandler.doHandler(handlerBO);
        }

        if (ht) {
            this.afterHandler(handlerBO);
        }

    }

    public abstract boolean preHandler(T handlerBO);

    public abstract void handleAction(T handlerBO);

    public abstract void afterHandler(T handlerBO);

    protected Integer nextAvailableSeatNo(List<Integer> seatNos, Integer curSeatNo) {
        if (CollectionUtils.isEmpty(seatNos) || seatNos.size() < 1) {
            return -1;
        }
        int result = curSeatNo;
        for (int i = 0; i < 8; i++) {
            int des = (result + i) % 8 + 1;
            if (seatNos.contains(des)) {
                return des;
            }
        }
        return -1;
    }

}
