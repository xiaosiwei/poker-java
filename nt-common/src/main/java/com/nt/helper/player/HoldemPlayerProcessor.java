package com.nt.helper.player;

import com.nt.model.bo.game.holdem.HoldemPlayerBO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.utils.JacksonUtils;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Component
public class HoldemPlayerProcessor implements IPlayerProcessor {
    @Override
    public PlayerDO initBizValue(PlayerDO playerDO, TableDO tableDO) {
        HoldemPlayerBO playerBO = new HoldemPlayerBO();
        playerBO.setHoldCards(null);
        playerBO.setFolded(0);
        playerBO.setCurrentBet(BigDecimal.ZERO);

        playerDO.setBizValue(JacksonUtils.toJsonString(playerBO));
        return playerDO;
    }
}
