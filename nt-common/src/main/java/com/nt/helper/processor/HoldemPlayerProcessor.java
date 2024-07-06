package com.nt.helper.processor;

import com.google.common.collect.Lists;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.TableAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.bo.game.holdem.HoldemGamePlayerRelationBO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemTableActionMsgVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.GamePlayerRelationRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.service.AppUserWalletService;
import com.nt.utils.SimpleSnowflake;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemPlayerProcessor {
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private AppUserWalletService walletService;
    @Resource
    private HoldemPlayerReadyCache playerReadyCache;
    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;

    public void maskPlayerCards(List<HoldemPlayerResVO> players, Long userId) {
        if (CollectionUtils.isEmpty(players)) {
            return;
        }
        for (HoldemPlayerResVO player : players) {
            if (!userId.equals(player.getUserId())) {
                player.setHoldCards(Lists.newArrayList());
            }
        }
    }

    public List<HoldemPlayerResVO> listPlayerResByGameId(Long gameId) {
        List<GamePlayerRelationDO> relationList = gamePlayerRelationRepository.listByGameId(gameId);
        if (CollectionUtils.isEmpty(relationList)) {
            return new ArrayList<>();
        }
        List<PlayerDO> playerDOS = playerRepository.listByIds(relationList.stream().map(GamePlayerRelationDO::getPlayerId).collect(Collectors.toList()));
        return buildHoldemPlayerResVO4DO(playerDOS, relationList);
    }

    public static List<HoldemPlayerResVO> buildHoldemPlayerResVO(List<PlayerDO> playerDOS) {
        List<HoldemPlayerResVO> result = Lists.newArrayList();
        for (PlayerDO playerDO : playerDOS) {
            HoldemPlayerResVO resVO = new HoldemPlayerResVO(playerDO, null);
            result.add(resVO);
        }
        return result;
    }


    public static List<HoldemPlayerResVO> buildHoldemPlayerResVO4DO(List<PlayerDO> playerDOS, List<GamePlayerRelationDO> relationList) {

        Map<Long, PlayerDO> playerMap = playerDOS.stream().collect(Collectors.toMap(PlayerDO::getId, player -> player));

        List<HoldemPlayerResVO> result = Lists.newArrayList();

        for (GamePlayerRelationDO relationDO : relationList) {
            PlayerDO playerDO = playerMap.get(relationDO.getPlayerId());
            HoldemPlayerResVO resVO = new HoldemPlayerResVO(playerDO, relationDO);
            result.add(resVO);
        }
        return result;
    }

    public static List<HoldemPlayerResVO> buildHoldemPlayerResVO(List<PlayerDO> playerDOS, List<HoldemGamePlayerRelationBO> relationList) {
        Map<Long, PlayerDO> playerMap = playerDOS.stream().collect(Collectors.toMap(PlayerDO::getId, player -> player));
        List<HoldemPlayerResVO> result = Lists.newArrayList();
        for (GamePlayerRelationDO relationDO : relationList) {
            PlayerDO playerDO = playerMap.get(relationDO.getPlayerId());
            HoldemPlayerResVO resVO = new HoldemPlayerResVO(playerDO, relationDO);
            result.add(resVO);
        }
        return result;
    }

    public HoldemWssMsgVO playerLeave(TableDO tableDO, PlayerDO playerDO) {
        PlayerDO updated = new PlayerDO();
        updated.setId(playerDO.getId());
        //有剩余带入金额
        if (null != playerDO.getChipAmount() && BigDecimal.ZERO.compareTo(playerDO.getChipAmount()) < 0) {
            if (!walletService.op(playerDO.getUserId(), WalletTypeEnum.byCode(tableDO.getWalletType()),
                    WalletBizTypeEnum.HOLDEM_OUT, SimpleSnowflake.nextId() + "", playerDO.getChipAmount())) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_ADD_FAIL);
            }
            // 清理金额
            updated.setChipAmount(BigDecimal.ZERO);
            updated.setTotalChipAmount(BigDecimal.ZERO);
        }
        // 清理 游戏|业务数据
        updated.clearBiz();
        updated.setMarkStatus(PlayerMarkStatus.NORMAL.getCode());
        playerRepository.updateById(updated);
        //删除桌子ready缓存
        playerReadyCache.remove(tableDO.getId(), playerDO.getId());
        //构建消息
        HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
        HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
        tableAct.setAct(TableAction.LEAVE.getCode());
        tableAct.setAmt(BigDecimal.ZERO);
        tableAct.setAfterAmt(BigDecimal.ZERO);
        tableAct.setPlayerId(playerDO.getId());
        tableAct.setSeatNo(playerDO.getSeatNo());
        msgVO.setTableAct(tableAct);
        return msgVO;
    }

    public HoldemWssMsgVO playerLeave4CloseGame(TableDO tableDO, PlayerDO playerDO) {
        //有剩余带入金额
        if (null != playerDO.getChipAmount() && BigDecimal.ZERO.compareTo(playerDO.getChipAmount()) < 0) {
            if (!walletService.op(playerDO.getUserId(), WalletTypeEnum.byCode(tableDO.getWalletType()),
                    WalletBizTypeEnum.HOLDEM_OUT, SimpleSnowflake.nextId() + "", playerDO.getChipAmount())) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_ADD_FAIL);
            }
        }
        //删除桌子ready缓存
        playerReadyCache.remove(tableDO.getId(), playerDO.getId());
        //构建消息
        HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
        HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
        tableAct.setAct(TableAction.LEAVE.getCode());
        tableAct.setAmt(BigDecimal.ZERO);
        tableAct.setAfterAmt(BigDecimal.ZERO);
        tableAct.setPlayerId(playerDO.getId());
        tableAct.setSeatNo(playerDO.getSeatNo());
        msgVO.setTableAct(tableAct);
        return msgVO;
    }

    public List<PlayerDO> listAllByTableId(Long tableId) {
        return playerRepository.listAllByTableId(tableId);
    }
}
