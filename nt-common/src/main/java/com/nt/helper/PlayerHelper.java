package com.nt.helper;

import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Component
public class PlayerHelper {
    @Resource
    private PlayerRepository playerRepository;

    public PlayerDO updatePlayerInfo(PlayerDO playerDO, TableDO tableDO, BigDecimal buyInAmount, Boolean isView) {
        //更新带入金额
        if (null != buyInAmount && buyInAmount.compareTo(BigDecimal.ZERO) > 0) {
            playerDO.setChipAmount(playerDO.getChipAmount().add(buyInAmount));
            playerDO.setTotalChipAmount(playerDO.getTotalChipAmount().add(buyInAmount));
        }
        playerDO.setTableId(tableDO.getId());
        playerDO.setStatus(isView ? PlayerStatus.VIEW.getCode() : PlayerStatus.SIT_DOWN.getCode());
        playerDO.setRoomType(tableDO.getRoomType());

        if (!isView) {
            List<PlayerDO> buyInPlayers = playerRepository.listOnTableByTableId(tableDO.getId());
            playerDO.setSeatNo(this.calcNextSeatNo(buyInPlayers));
        }
        playerRepository.updateById(playerDO);
        return playerDO;
    }

    private Integer calcNextSeatNo(List<PlayerDO> buyInPlayers) {
        if (CollectionUtils.isEmpty(buyInPlayers)) {
            return 1;
        }

        List<Integer> existNos = Lists.transform(buyInPlayers, PlayerDO::getSeatNo);
        for (int i = 1; i <= 8; i++) {
            if (!existNos.contains(i)) {
                return i;
            }
        }
        return null;
    }
}
