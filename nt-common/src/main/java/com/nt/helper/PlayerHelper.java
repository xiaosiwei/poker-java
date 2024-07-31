package com.nt.helper;

import com.google.common.collect.Lists;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class PlayerHelper {
    @Resource
    private PlayerRepository playerRepository;

    public PlayerDO updatePlayerInfo(PlayerDO playerDO, TableDO tableDO, BigDecimal buyInAmount, Integer seatNo, Boolean isView) {
        //更新带入金额
        if (null != buyInAmount && buyInAmount.compareTo(BigDecimal.ZERO) > 0) {
            playerDO.setChipAmount(playerDO.getChipAmount().add(buyInAmount));
            playerDO.setTotalChipAmount(playerDO.getTotalChipAmount().add(buyInAmount));
        }
        playerDO.setTableId(tableDO.getId());
        playerDO.setStatus(isView ? PlayerStatus.VIEW.getCode() : PlayerStatus.SIT_DOWN.getCode());
        playerDO.setMarkStatus(PlayerMarkStatus.NORMAL.getCode());
        playerDO.setRoomType(tableDO.getRoomType());

        if (!isView) {
            List<PlayerDO> buyInPlayers = playerRepository.listOnTableByTableId(tableDO.getId());
            if (CollectionUtils.isNotEmpty(buyInPlayers)) {
                //如果当前用户已经坐下，则过滤。
                buyInPlayers = buyInPlayers.stream().filter(play -> play.getId().compareTo(playerDO.getId()) != 0)
                        .collect(Collectors.toList());
            }
            Integer successSeatNo = this.calcNextSeatNo(buyInPlayers, seatNo);
            if (null == successSeatNo) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SEAT_FAIL);
            }
            playerDO.setSeatNo(successSeatNo);
        }
        playerRepository.updateById(playerDO);
        return playerDO;
    }

    private Integer calcNextSeatNo(List<PlayerDO> buyInPlayers, Integer seatNo) {
        if (CollectionUtils.isEmpty(buyInPlayers)) {
            if (Objects.nonNull(seatNo) && seatNo != 0) {
                return seatNo;
            }
            return 1;
        }
        List<Integer> existNos = Lists.transform(buyInPlayers, PlayerDO::getSeatNo);

        if (null == seatNo) {
            for (int i = 1; i <= 8; i++) {
                if (!existNos.contains(i)) {
                    return i;
                }
            }
        } else {
            if (existNos.contains(seatNo)) { //被别人坐了
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SEAT_FAIL);
            }
            return seatNo;
        }
        return null;
    }
}
