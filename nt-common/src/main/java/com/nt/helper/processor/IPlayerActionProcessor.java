package com.nt.helper.processor;

import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;

import java.math.BigDecimal;

public interface IPlayerActionProcessor {
    String createPlayerActionBO(PlayerDO playerDO, GameDO gameDO, Integer playerAction, BigDecimal opAmount);
}
