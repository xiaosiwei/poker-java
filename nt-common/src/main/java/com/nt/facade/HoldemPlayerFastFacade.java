package com.nt.facade;

import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.model.req.game.BuyInReqVO;
import com.nt.model.req.game.FastBuyInReqVO;
import com.nt.model.req.game.QuickJoinParamVO;
import com.nt.model.res.Holdem.JoinResVO;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.utils.TableQueueUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class HoldemPlayerFastFacade {

    @Resource
    private RedisLock redisLock;

    @Resource
    private TableRepository tableRepository;

    @Resource
    private TableRuleRepository tableRuleRepository;

    @Resource
    private HoldemPlayerFacade holdemPlayerFacade;

    public JoinResVO buyInFast(AppUserDO userLogin, FastBuyInReqVO reqVO) {
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.FAST_GAME_QUEUE, reqVO.getQueueKey())) {
            if (!lock.getSuccess()) {
                log.warn("quick ready，lock fail, queueKey={}", reqVO.getQueueKey());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            QuickJoinParamVO paramVO = TableQueueUtils.getQueueParam(reqVO.getQueueKey());
            TableDO tableDO = tableRepository.getOneQuickTable(paramVO);
            if (null == tableDO) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.NO_FREE_TABLES);
            }
            TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
            BuyInReqVO buyInReqVO = new BuyInReqVO();
            buyInReqVO.setBuyInAmount(tableRuleDO.getMinBuyInAmount());
            buyInReqVO.setTableId(tableDO.getId());
            JoinResVO resVO = holdemPlayerFacade.buyIn(userLogin, buyInReqVO);
            resVO.setAlreadyJoinTableId(tableDO.getId());
            return resVO;
        } catch (Throwable t) {
            if (t instanceof APIRuntimeException) {
                throw (APIRuntimeException) t;
            }
            log.error("unknow exception", t);
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }
    }
}
