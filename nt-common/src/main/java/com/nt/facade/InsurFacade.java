package com.nt.facade;

import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.HoldemGameStageV1;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.model.bo.PlayerActionBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/5/31
 **/
@Component
@Slf4j
public class InsurFacade {

    @Resource
    private PlayerActionRepository playerActionRepository;

    /**
     * 返回可以购买保险的玩家ID，不可购买保险则返回null
     */
    public Long insurBuyerId(GameDO gameDO) {

        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);

        if (!HoldemGameStage.SHOWHAND.equalByCode(gameBO.getCurrentStage())) {
            return null;
        }
        List<PlayerActionBO<HoldemPlayerActionBO>> actionList = playerActionRepository.listBOByGameId(gameDO.getId(), HoldemPlayerActionBO.class);

        Map<Integer, List<PlayerActionBO<HoldemPlayerActionBO>>> actMap = actionList.stream().collect(Collectors.groupingBy(act -> act.getActionBO().getGameStage()));

        Integer lastAllInStage = 0;

        for (Integer stage : actMap.keySet()) {
            lastAllInStage = Math.max(stage, lastAllInStage);
        }

        List<PlayerActionBO<HoldemPlayerActionBO>> lastStageActionList = actMap.get(lastAllInStage);

        //ALL IN 数据
        List<PlayerActionBO<HoldemPlayerActionBO>> allinActionList = actionList.stream()
                .filter(bo -> null != bo.getActionBO() && HoldemPlayerAction.ALL_IN.equalByCode(bo.getActionBO().getAction()))
                .collect(Collectors.toList());
        //剔除ALL IN 数据
        if (CollectionUtils.isNotEmpty(allinActionList)) {
            actionList.removeAll(allinActionList);
        }

        // TODO: 2024/5/31 待实现

        return null;

    }

}
