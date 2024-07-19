package com.nt.facade;

import com.nt.common.cache.HoldemQuickGamePlayerQueue;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.model.req.game.QuickJoinParamVO;
import com.nt.model.req.game.QuickReadyReqVO;
import com.nt.model.res.Holdem.HoldemReadyResVO;
import com.nt.repository.user.domain.AppUserDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

@Component
@Slf4j
public class HoldemPlayerQuickFacade {

    @Resource
    private HoldemQuickGamePlayerQueue quickGamePlayerQueue;

    @Resource
    private RedisLock redisLock;

    public HoldemReadyResVO quickReady(AppUserDO userLogin, QuickReadyReqVO reqVO) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.USER_ID, userLogin.getId())) {
            if (!lock.getSuccess()) {
                log.warn("quick ready，lock fail, userId={}", userLogin.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            //加入队列
            quickGamePlayerQueue.joinQueue(reqVO.getQueueKey(), userLogin.getId());

            QuickJoinParamVO joinParamVO = getQueueParam(reqVO.getQueueKey());
            //尝试开始游戏
            Set<Long> playerIds = quickGamePlayerQueue.listPlayerIds(reqVO.getQueueKey(), joinParamVO.getPlayerNumLimit());
            if (CollectionUtils.isNotEmpty(playerIds) && playerIds.size() == joinParamVO.getPlayerNumLimit()) {

            }
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
        return null;
    }

    private static String buildQueueKey(Integer walletType, Integer tableType, Integer tableScale, Integer playerNumLimit){
        return walletType + "_" + tableType + "_" + tableScale + "_" + playerNumLimit;
    }

    private static QuickJoinParamVO getQueueParam(String joinKey){
        if (StringUtils.isBlank(joinKey)) {
            throw new IllegalArgumentException("joinKey is blank!");
        }

        String[] paramArr = joinKey.split("_");

        if (paramArr.length != 4) {
            throw new IllegalArgumentException("joinKey is invalid!");
        }

        return QuickJoinParamVO.builder()
                .walletType(Integer.parseInt(paramArr[0]))
                .tableType(Integer.parseInt(paramArr[1]))
                .tableScale(Integer.parseInt(paramArr[2]))
                .playerNumLimit(Integer.parseInt(paramArr[3]))
                .build();
    }

}
