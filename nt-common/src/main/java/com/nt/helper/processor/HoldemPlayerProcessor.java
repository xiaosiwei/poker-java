package com.nt.helper.processor;

import com.google.common.collect.Lists;
import com.nt.model.bo.game.holdem.HoldemCardBO;
import com.nt.model.bo.game.holdem.HoldemPlayerBO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.utils.JacksonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component
public class HoldemPlayerProcessor implements IPlayerProcessor {
    @Resource
    private TableRepository tableRepository;
    @Resource
    private PlayerRepository playerRepository;

    @Override
    public PlayerDO initBizValue(PlayerDO playerDO, TableDO tableDO) {
        HoldemPlayerBO playerBO = new HoldemPlayerBO();
        playerBO.setHoldCards(null);
        playerBO.setFolded(0);
        playerBO.setCurrentBet(BigDecimal.ZERO);

        playerDO.setBizValue(JacksonUtils.toJsonString(playerBO));
        return playerDO;
    }

    public List<HoldemPlayerResVO> maskPlayerCards(List<HoldemPlayerResVO> players, Long userId) {
        List<HoldemPlayerResVO> result = Lists.newArrayList();
        if (CollectionUtils.isEmpty(players)) {
            return result;
        }

        for (HoldemPlayerResVO player : players) {
            if (!userId.equals(player.getUserId())) {
                player.setHoldCards(Lists.newArrayList());
            }
            result.add(player);
        }

        return result;
    }

    public List<HoldemPlayerResVO> buildPlayerResList(Long tableId) {
        TableDO tableDO = tableRepository.getById(tableId);
        if (Objects.isNull(tableDO.getGameId())) {
            return Lists.newArrayList();
        }

        List<PlayerDO> playerDOS = playerRepository.listOnlineByTableId(tableDO.getGameId());
        List<HoldemPlayerResVO> result = Lists.newArrayList();
        for (PlayerDO playerDO : playerDOS) {
            HoldemPlayerResVO resVO = new HoldemPlayerResVO();
            BeanUtils.copyProperties(playerDO, resVO);
            HoldemPlayerBO playerBO = JacksonUtils.parseObject(playerDO.getBizValue(), HoldemPlayerBO.class);
            resVO.setFolded(playerBO.getFolded());
            resVO.setHoldCards(Arrays.asList(JacksonUtils.parseArray(playerBO.getHoldCards(), HoldemCardBO.class)));
            resVO.setCurrentBet(playerBO.getCurrentBet());

            result.add(resVO);
        }

        return result;
    }
}
