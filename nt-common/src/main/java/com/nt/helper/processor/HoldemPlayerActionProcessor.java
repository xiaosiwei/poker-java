package com.nt.helper.processor;

import com.google.common.collect.Lists;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.model.res.Holdem.HoldemPlayerActionResVO;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.utils.JacksonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
public class HoldemPlayerActionProcessor implements IPlayerActionProcessor {
    @Resource
    private PlayerActionRepository playerActionRepository;

    public List<HoldemPlayerActionResVO> buildPlayerActionRes(Long gameId) {
        List<PlayerActionDO> playerActionDOS = playerActionRepository.listByGameId(gameId);
        List<HoldemPlayerActionResVO> result = Lists.newArrayList();
        if (CollectionUtils.isEmpty(playerActionDOS)) {
            return result;
        }

        for (PlayerActionDO playerActionDO : playerActionDOS) {
            HoldemPlayerActionBO playerActionBO = JacksonUtils.parseObject(playerActionDO.getBizValue(), HoldemPlayerActionBO.class);
            HoldemPlayerActionResVO resVO = new HoldemPlayerActionResVO();
            BeanUtils.copyProperties(playerActionBO, resVO);
            resVO.setGameStage(playerActionBO.getGameStage());
            resVO.setAction(playerActionBO.getAction());
            resVO.setBeforeGameBet(playerActionBO.getBeforeGameBet());
            resVO.setAfterGameBet(playerActionBO.getAfterGameBet());

            result.add(resVO);
        }

        return result;
    }
}
