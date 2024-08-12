package com.nt.helper.processor;

import com.google.common.collect.Lists;
import com.nt.common.cache.PlayerStandUpExpireCache;
import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.TableAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.Card;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemTableActionMsgVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.HoldemPlayerStatRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.service.AppUserWalletService;
import com.nt.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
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
    private HoldemPlayerStatRepository holdemPlayerStatRepository;

    @Resource
    private TableRepository tableRepository;

    @Resource
    private PlayerStandUpExpireCache playerStandUpExpireCache;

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



    public static List<HoldemPlayerResVO> buildHoldemPlayerResVO(List<PlayerDO> playerDOS, List<GamePlayerRelationDO> relationList, List<Card> commCards) {
        Map<Long, PlayerDO> playerMap = playerDOS.stream().collect(Collectors.toMap(PlayerDO::getId, player -> player));
        List<HoldemPlayerResVO> result = Lists.newArrayList();

        HandEvaluator evaluator = new HandEvaluator();

        for (GamePlayerRelationDO relationDO : relationList) {
            PlayerDO playerDO = playerMap.get(relationDO.getPlayerId());
            HoldemPlayerResVO resVO = new HoldemPlayerResVO(playerDO, relationDO);
            //设置牌型
            if (CollectionUtils.isNotEmpty(resVO.getHoldCards())) {
                PokerHand hand = evaluator.evaluateHand(resVO.getHoldCards(), commCards);
                resVO.setPokerHand(hand);
//                resVO.setHandRank(hand.getRank());
            }
            result.add(resVO);
        }
        return result;
    }

    @Transactional(rollbackFor = Throwable.class)
    public void playerLeave(TableDO tableDO, PlayerDO playerDO, Boolean notifyMe) {
        if (playerDO.getTableId() != null) {
            tableRepository.subCurrentPlayerNum(playerDO.getTableId(), 1);
        }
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
            playerDO.setChipAmount(BigDecimal.ZERO);
            playerDO.setTotalChipAmount(BigDecimal.ZERO);
            //新增带出统计
            AsyncUtils.execute(() -> holdemPlayerStatRepository.saveBuyInOutStat(tableDO.getAdminUserId(), tableDO.getId(), playerDO.getId(), playerDO.getUserId(),
                    tableDO.getWalletType(), playerDO.getChipAmount(), BigDecimal.ZERO));
        }
        // 清理 游戏|业务数据
        updated.clearBiz();
        updated.setMarkStatus(PlayerMarkStatus.NORMAL.getCode());
        playerDO.clearBiz();
        playerDO.setTotalChipAmount(BigDecimal.ZERO);
        playerRepository.updateById(updated);
        //构建消息
        HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
        HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
        tableAct.setAct(TableAction.LEAVE.getCode());
        tableAct.setAmt(BigDecimal.ZERO);
        tableAct.setAfterAmt(BigDecimal.ZERO);
        tableAct.setPlayerId(playerDO.getId());
        tableAct.setSeatNo(playerDO.getSeatNo());
        msgVO.getTableActList().add(tableAct);
        log.info("player leave -> userId={}, tableId={}", playerDO.getUserId(), tableDO.getId());
        //发送离场wss消息
        WssFacade wssFacade = SpringContext.getBean(WssFacade.class);
        wssFacade.send4HoldemWithExtUsers(tableDO.getId(), notifyMe ? Arrays.asList(playerDO.getUserId()) : null, msgVO);
    }

    @Transactional(rollbackFor = Throwable.class)
    public void playerLeave(TableDO tableDO, PlayerDO playerDO) {
        this.playerLeave(tableDO, playerDO, true);
    }

    @Transactional(rollbackFor = Throwable.class)
    public HoldemTableActionMsgVO playerLeaveTemp(TableDO tableDO, PlayerDO playerDO) {
        if (playerDO.getTableId() != null) {
            tableRepository.subCurrentPlayerNum(tableDO.getId(), 1);
        }
        //有剩余带入金额
        if (null != playerDO.getChipAmount() && BigDecimal.ZERO.compareTo(playerDO.getChipAmount()) < 0) {
            if (!walletService.op(playerDO.getUserId(), WalletTypeEnum.byCode(tableDO.getWalletType()),
                    WalletBizTypeEnum.HOLDEM_OUT, SimpleSnowflake.nextId() + "", playerDO.getChipAmount())) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.WALLET_ADD_FAIL);
            }
            // 清理金额
            playerDO.setChipAmount(BigDecimal.ZERO);
            playerDO.setTotalChipAmount(BigDecimal.ZERO);
            //新增带出统计
            AsyncUtils.execute(() -> holdemPlayerStatRepository.saveBuyInOutStat(tableDO.getAdminUserId(), tableDO.getId(), playerDO.getId(), playerDO.getUserId(),
                    tableDO.getWalletType(), BigDecimal.ZERO, playerDO.getChipAmount()));
        }
        // 清理 游戏|业务数据
        playerDO.clearBiz();
        playerDO.setMarkStatus(PlayerMarkStatus.NORMAL.getCode());
        playerDO.setStatus(PlayerStatus.LEAVE.getCode());
        //构建消息
        HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
        tableAct.setAct(TableAction.LEAVE.getCode());
        tableAct.setAmt(BigDecimal.ZERO);
        tableAct.setAfterAmt(BigDecimal.ZERO);
        tableAct.setPlayerId(playerDO.getId());
        tableAct.setSeatNo(playerDO.getSeatNo());
        return tableAct;
    }

    public List<PlayerDO> listAllByTableId(Long tableId) {
        return playerRepository.listAllByTableId(tableId);
    }

    public HoldemTableActionMsgVO standUp(PlayerDO playerDO, Boolean updateDB, Boolean needBuyIn) {
        log.warn("user stand up，, playerId={}, tableId={}", playerDO.getId(), playerDO.getTableId());
        if (updateDB) {
            PlayerDO update = new PlayerDO();
            update.setId(playerDO.getId());
            update.setStatus(PlayerStatus.STAND_UP.getCode());
            playerRepository.updateById(update);
        }
        playerDO.setStatus(PlayerStatus.STAND_UP.getCode());
        //保存超时离场消息
        Long expireMills = playerStandUpExpireCache.set(playerDO.getUserId());
        //构建WSS消息
        HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
        tableAct.setAct(TableAction.STAND_UP.getCode());
        tableAct.setAmt(BigDecimal.ZERO);
        tableAct.setAfterAmt(playerDO.getChipAmount());
        tableAct.setPlayerId(playerDO.getId());
        tableAct.setSeatNo(playerDO.getSeatNo());
        tableAct.setStandUpExpireMills(expireMills);
        tableAct.setNeedBuyIn(needBuyIn);
        return tableAct;

    }

    public HoldemTableActionMsgVO sitDown(PlayerDO playerDO) {
        log.warn("user sit down，, playerId={}, tableId={}", playerDO.getId(), playerDO.getTableId());
        PlayerDO update = new PlayerDO();
        update.setId(playerDO.getId());
        update.setStatus(PlayerStatus.SIT_DOWN.getCode());
        update.setMarkStatus(PlayerMarkStatus.NORMAL.getCode());
        playerRepository.updateById(update);
        //构建WSS消息
        HoldemTableActionMsgVO tableAct = new HoldemTableActionMsgVO();
        tableAct.setAct(TableAction.SIT_DOWN.getCode());
        tableAct.setAmt(BigDecimal.ZERO);
        tableAct.setAfterAmt(playerDO.getChipAmount());
        tableAct.setPlayerId(playerDO.getId());
        tableAct.setSeatNo(playerDO.getSeatNo());
        //删除站起超时配置
        playerStandUpExpireCache.remove(playerDO.getUserId().toString());
        return tableAct;

    }
}
