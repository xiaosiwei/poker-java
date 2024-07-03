package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.model.bo.game.holdem.HoldemPlayerBO;
import com.nt.model.res.Holdem.HoldemPlayerActionResVO;
import com.nt.repository.game.PlayerActionRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.JacksonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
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

    @Override
    public String createPlayerActionBO(PlayerDO playerDO, GameDO gameDO, Integer playerAction, BigDecimal opAmount) {
        HoldemPlayerActionBO playerActionBO = new HoldemPlayerActionBO();
        playerActionBO.setAction(playerAction);
        if (null != gameDO) {
            HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
            playerActionBO.setGameStage(gameBO.getCurrentStage());
            playerActionBO.setBeforeGameBet(gameBO.getPot());
            playerActionBO.setAfterGameBet(null == opAmount ? gameBO.getPot() : gameBO.getPot().add(opAmount));
        } else {
            playerActionBO.setGameStage(-1);
            playerActionBO.setBeforeGameBet(BigDecimal.ZERO);
            playerActionBO.setAfterGameBet(BigDecimal.ZERO);
        }
        return JSON.toJSONString(playerActionBO);
    }
}
