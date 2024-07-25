package com.nt.common.cache;

import com.nt.common.cache.base.ZSetCache;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.model.bo.ActionExpireBO;
import com.nt.model.bo.RankBO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static com.nt.common.constants.AppConstant.ACTION_EXPIRE_KEY;

/**
 * @Author tutu
 * @Date 2024/6/21
 **/
@Component
public class ActionExpireCache extends ZSetCache {

    private static final long DEF_EXPIRE_MILLS = 11000L;

    @Override
    protected Long timeout() {
        return null;
    }

    @Override
    protected String prefix() {
        return "ACTION_EXPIRE";
    }

    public long add(PlayerExpireAction action, Long gameId, Long playerId, Long actionId, Long expireMills) {
        String key = String.format(ACTION_EXPIRE_KEY, action.name(), gameId, playerId, actionId);
        this.add(key, expireMills);
        return expireMills;
    }

    public void remove(PlayerExpireAction action, Long gameId, Long playerId, Long actionId) {
        String key = String.format(ACTION_EXPIRE_KEY, action.name(), gameId, playerId, actionId);
        super.del(key);
    }

    public long getExpireMills(PlayerExpireAction action, Long gameId, Long playerId) {
        String key = String.format(ACTION_EXPIRE_KEY, action.name(), gameId, playerId);
        Double expireMills = super.get(key);
        return null == expireMills ? 0L : expireMills.longValue();
    }

    public List<ActionExpireBO> expireList() {
        long cur = System.currentTimeMillis();
        List<RankBO> rankList = super.range(0, cur);
        List<ActionExpireBO> resList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(rankList)) {
            for (RankBO rankBO : rankList) {
                String[] bizParams = rankBO.getKey().split("_");
                resList.add(new ActionExpireBO(PlayerExpireAction.valueOf(bizParams[0]),
                        Long.parseLong(bizParams[1]), Long.parseLong(bizParams[2]), Long.parseLong(bizParams[3])));
            }
        }
        return resList;
    }

}
