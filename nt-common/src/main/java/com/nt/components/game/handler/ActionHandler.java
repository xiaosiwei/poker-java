package com.nt.components.game.handler;

import com.nt.common.cache.GameActionExpireCache;
import com.nt.model.bo.game.ActionHandlerBO;
import com.nt.repository.game.HoldemPlayerStatRepository;
import com.nt.service.GamingDataService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
public abstract class ActionHandler<T extends ActionHandlerBO> {

    public static final Long ACTION_EXPIRE_SECONDS = 600L;

    public static final Long INCR_EXPIRE_SECONDS = 600L;

    @Resource
    protected GamingDataService gamingDataService;

    private ActionHandler<T> nextHandler;

    @Resource
    protected HoldemPlayerStatRepository holdemPlayerStatRepository;

    @Resource
    protected GameActionExpireCache gameActionExpireCache;

    public ActionHandler<T> nextHandler(ActionHandler<T> nextHandler) {
        this.nextHandler = nextHandler;
        return nextHandler;
    }

    public void doHandler(T handlerBO){
        long start = System.currentTimeMillis();
        boolean ht = this.preHandler(handlerBO);
        log.info("Responsibility chain -> {}, method:{}, ht={}, cost:{}", this.getClass().getSimpleName(), "preHandler", ht, System.currentTimeMillis() - start);

        if (ht) {
            long begin = System.currentTimeMillis();
            this.handleAction(handlerBO);
            log.info("Responsibility chain -> {}, method:{}, cost:{}", this.getClass().getSimpleName(), "handleAction", System.currentTimeMillis() - begin);
        }

        if (this.nextHandler != null) {
            this.nextHandler.doHandler(handlerBO);
        }

        if (ht) {
            long begin = System.currentTimeMillis();
            this.afterHandler(handlerBO);
            log.info("Responsibility chain -> {}, method:{}, cost:{}", this.getClass().getSimpleName(), "afterHandler", System.currentTimeMillis() - begin);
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
