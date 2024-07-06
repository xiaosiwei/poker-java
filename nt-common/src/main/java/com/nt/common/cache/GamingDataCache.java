package com.nt.common.cache;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.base.HashCache;
import com.nt.model.bo.game.ActionHandlerBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.HoldemActionRuntimeBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * 存储用户观战信息
 */
@Slf4j
@Component
public class GamingDataCache extends HashCache<ActionHandlerBO> {

    @Override
    protected String prefix() {
        return "GAMING:DATA";
    }

    @Override
    protected Long timeout() {
        return 24 * 60 * 60 * 1000L; //24小时有效期
    }


    public HoldemActionHandlerBO getHoldemActionHandlerBO(Long gameId, Long playerId) {
        long begin = System.currentTimeMillis();
        ActionHandlerBO handlerBO = this.get(gameId.toString());
        log.info("获取游戏业务数据缓存，耗时:{}", System.currentTimeMillis() - begin);
        if (null == handlerBO) {
            return null;
        }
        HoldemActionHandlerBO resultBO = new HoldemActionHandlerBO();
        BeanUtils.copyProperties(handlerBO, resultBO);
        resultBO.setTableBO(JSON.parseObject(resultBO.getTableDO().getBizValue(), HoldemTableBO.class));
        resultBO.setTableRuleBO(JSON.parseObject(resultBO.getTableRuleDO().getBizValue(), HoldemTableRuleBO.class));
        resultBO.setGameBO(JSON.parseObject(resultBO.getGameDO().getBizValue(), HoldemGameBO.class));
        if (null != playerId) {
            resultBO.setPlayerDO(resultBO.getPlayerList().stream().filter(play -> play.getId().equals(playerId)).findFirst().orElse(null));
            resultBO.setRelationBO(resultBO.getRelationList().stream().filter(relation -> relation.getPlayerId().equals(playerId)).findFirst().orElse(null));
            if (null != resultBO.getRelationBO()) {
                resultBO.setPlayerBO(JSON.parseObject(resultBO.getRelationBO().getBizValue(), HoldemGamePlayerBO.class));
            }
        }
        resultBO.setRunningData(new HoldemActionRuntimeBO());
        log.info("获取游戏业务数据&&数据组装，耗时:{}", System.currentTimeMillis() - begin);
        return resultBO;
    }

}
