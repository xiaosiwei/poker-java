package com.nt.components.game.handler.impl.action;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.ActionExpireCache;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerMarkStatus;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.components.game.handler.ActionHandler;
import com.nt.facade.DividendFacade;
import com.nt.facade.WssFacade;
import com.nt.helper.PlayerActionHelper;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.HoldemActionRuntimeBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.model.res.Holdem.HoldemNextActionVO;
import com.nt.model.res.Holdem.HoldemTableActionMsgVO;
import com.nt.model.res.Holdem.HoldemWssGameActionMsgVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.AsyncUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.web3j.utils.Async;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemActionHandler extends ActionHandler<HoldemActionHandlerBO> {

    @Resource
    private ActionExpireCache actionExpireCache;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;

    @Resource
    private HoldemPlayerReadyCache playerReadyCache;

    @Resource
    private WssFacade wssFacade;

    @Resource
    private DividendFacade dividendFacade;

    @Resource
    private PlayerActionHelper playerActionHelper;

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {
        //前注是所有人都需要下的
        if (handlerBO.getRunningData().getPlayerAction().isPreAct()) {
            return true;
        }

        List<Integer> acts = handlerBO.getGameBO().getCurActs();
        if (CollectionUtils.isNotEmpty(acts) && !acts.contains(handlerBO.getRunningData().getPlayerAction().getCode())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
        }

        if (!GameStatus.RUNNING.equalByCode(handlerBO.getGameDO().getStatus())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.GAME_NOT_RUNNING);
        }

        if (!TableStatus.RUNNING.equalByCode(handlerBO.getTableDO().getStatus())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.TABLE_NOT_RUNNING);
        }

        if (!handlerBO.getPlayerDO().getTableId().equals(handlerBO.getTableDO().getId())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.FUCK_MSG);
        }

        if (!handlerBO.getGameBO().getCurSeatNo().equals(handlerBO.getPlayerDO().getSeatNo())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.NOT_YOUR_ROUND);
        }

        if (null != handlerBO.getRunningData().getAmount() && handlerBO.getRunningData().getPlayerAction().isSelfDefAmtAct()) {
            if (handlerBO.getRunningData().getAmount().compareTo(handlerBO.getPlayerDO().getChipAmount()) > 0) {
                log.warn("当前玩家剩余注额不足，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.ERROR_BET_AMOUNT);
            }

            BigDecimal minBetAmount = handlerBO.getGameBO().getCurrentBetAmount().subtract(handlerBO.getPlayerBO().getCurrentBet());
            if (handlerBO.getRunningData().getAmount().compareTo(minBetAmount) < 0) {
                log.warn("当前玩家操作金额低于最小跟注金额，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
            }

            if (handlerBO.getRunningData().getAmount().compareTo(handlerBO.getGameBO().getCurrentRaise().multiply(BigDecimal.valueOf(2))) < 0) {
                log.warn("当前玩家加注金额小于当前注额的两倍，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
            }

            if (handlerBO.getRunningData().getAmount().compareTo(handlerBO.getTableRuleBO().getMinRaiseAmount()) < 0) {
                log.warn("当前玩家加注金额小于最小加注金额，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
            }

            if (handlerBO.getRunningData().getAmount().compareTo(handlerBO.getTableRuleBO().getMaxRaiseAmount()) > 0) {
                log.warn("当前玩家加注金额超过最大加注金额，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
            }
        }
        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {

        switch (handlerBO.getRunningData().getPlayerAction()) {
            case FOLD:
                this.fold(handlerBO);
                break;
            case ANTE:
            case BET_BIG_BLIND:
            case BET_SMALL_BLIND:
            case CALL:
            case GUN:
            case RAISE:
            case ALL_IN:
                this.bet(handlerBO);
        }

        HoldemPlayerAction curAction = handlerBO.getRunningData().getPlayerAction();
        //当前动作消息
        if (null != curAction && !curAction.isPreAct()) {
            handlerBO.getRunningData().getWssVO().setGameAct(this.buildHoldemWssGameActionMsgVO(handlerBO));
        }

        List<GamePlayerRelationDO> activePlayers = handlerBO.getRelationList().stream().filter(relationDO -> !BizPlayerStatus.isFinalByCode(relationDO.getBizPlayerStatus()))
                .collect(Collectors.toList());
        //下一个用户座位号计算
        Integer nextSeatNo = this.nextAvailableSeatNo(activePlayers.stream().map(GamePlayerRelationDO::getSeatNo).collect(Collectors.toList()),
                handlerBO.getGameBO().getCurSeatNo());
        log.info("游戏动作位置流转到下一个位置, gameId={}, nextSeatNo={}", handlerBO.getGameDO().getId(), nextSeatNo);
        //更新下一个位置
        handlerBO.getGameBO().setCurSeatNo(nextSeatNo);
        //下个动作消息
        if (nextSeatNo != -1) {
            if (null != curAction && (!curAction.isPreAct() || HoldemPlayerAction.BET_BIG_BLIND.equals(curAction))) {
                HoldemNextActionVO nextActionVO = this.buildHoldemNextActionVO(handlerBO, nextSeatNo);
                long expireMills = actionExpireCache.add(PlayerExpireAction.FOLD, handlerBO.getGameDO().getId(), nextActionVO.getPlayerId());
                nextActionVO.setExpireMills(expireMills);
                handlerBO.getGameBO().setCurActs(nextActionVO.getActs());
                handlerBO.getGameBO().setCurActExpireMills(expireMills);
                if (!HoldemPlayerAction.BET_BIG_BLIND.equals(curAction)) {
                    handlerBO.getRunningData().getWssVO().setNextAct(nextActionVO);
                }
            }
        }
        //删除超时缓存
        actionExpireCache.remove(PlayerExpireAction.FOLD, handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId());
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {
        if (GameStatus.CLOSE.equalByCode(handlerBO.getGameDO().getStatus())) {
            this.doSettlement(handlerBO);
        } else {
            //游戏未结束之前数据不入库
            gamingDataService.refresh(handlerBO);
        }
        //WSS消息处理
        if (null != handlerBO.getRunningData().getWssVO() && CollectionUtils.isNotEmpty(handlerBO.getPlayerList())) {
            // 发送基础消息
            wssFacade.send4HoldemByTableId(handlerBO.getTableDO().getId(), handlerBO.getRunningData().getWssVO());
        }
    }

    protected void doSettlement(HoldemActionHandlerBO handlerBO) {
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            // 游戏结束 && 结算
            GameSettlementBO settlementBO = handlerBO.getRunningData().getWssVO().getSettlementBO();

            Map<Long, PlayerDO> playerDOMap = handlerBO.getPlayerList().stream().collect(Collectors.toMap(PlayerDO::getId, ply -> ply));

            List<GameSettlementBO.GameWinnerInfo> winners = settlementBO.getWinners();
            //处理胜利者逻辑
            this.doWinner(playerDOMap, winners);
            //处理保险逻辑
            this.doIncr(handlerBO, playerDOMap, winners);
            //清理退场玩家
            this.clearLeavePlayer(handlerBO);
            //分成逻辑处理
            this.doDividend(handlerBO.getRunningData());
            //重置游戏等待时间
            playerReadyCache.resetBeginMatchMills(handlerBO.getTableDO().getId());
            //刷新数据到存储(因为是结算，所以即使开启缓存也要强刷数据库)
            gamingDataService.refresh(handlerBO, true);
        });
        //统计
        AsyncUtils.execute(() -> this.doStat(handlerBO));
    }

    protected void doStat(HoldemActionHandlerBO handlerBO) {
        List<GameSettlementBO.GameWinnerInfo> winners = handlerBO.getRunningData().getWssVO().getSettlementBO().getWinners();
        List<Long> winnerPlayerIds = winners.stream().map(GameSettlementBO.GameWinnerInfo::getPlayerId).collect(Collectors.toList());
        //统计游戏场次
        for (GamePlayerRelationDO relationDO : handlerBO.getRelationList()) {
            holdemPlayerStatRepository.saveGameCountStat(relationDO.getTableId(), relationDO.getPlayerId(),
                    relationDO.getUserId(), relationDO.getWalletType(), 1, winnerPlayerIds.contains(relationDO.getPlayerId()) ? 1 : 0);
        }
        //统计行为
        List<PlayerActionDO> actionDOList = playerActionHelper.listByGameId(handlerBO.getGameDO().getId());
        Map<Long, List<PlayerActionDO>> actionMap = CollectionUtils.isEmpty(actionDOList) ? new HashMap<>()
                : actionDOList.stream().collect(Collectors.groupingBy(PlayerActionDO::getPlayerId));
        actionMap.forEach((playerId, actionList) -> {
            int allIn = 0;
            int raise = 0;
            int smallBind = 0;
            int bigBind = 0;
            Long tableId = actionList.get(0).getTableId();
            Long userId = actionList.get(0).getUserId();
            Integer walletType = actionList.get(0).getWalletType();
            for (PlayerActionDO actionDO : actionList) {
                HoldemPlayerActionBO actionBO = StringUtils.isBlank(actionDO.getBizValue())
                        ? null : JSON.parseObject(actionDO.getBizValue(), HoldemPlayerActionBO.class);
                if (null != actionBO) {
                    if (HoldemPlayerAction.BET_BIG_BLIND.equalByCode(actionBO.getAction())) {
                        bigBind = bigBind + 1;
                    } else if (HoldemPlayerAction.BET_SMALL_BLIND.equalByCode(actionBO.getAction())) {
                        smallBind = smallBind + 1;
                    } else if (HoldemPlayerAction.ALL_IN.equalByCode(actionBO.getAction())) {
                        allIn = allIn + 1;
                    } else if (HoldemPlayerAction.RAISE.equalByCode(actionBO.getAction())) {
                        raise = raise + 1;
                    }
                }
                if (allIn != 0 || raise != 0 || smallBind != 0 || bigBind != 0) {
                    holdemPlayerStatRepository.saveGameActStat(tableId, playerId, userId, walletType, smallBind, bigBind, allIn, raise);
                }
            }
        });
    }

    private void fold(HoldemActionHandlerBO handlerBO) {
        handlerBO.getRelationDO().setBizPlayerStatus(BizPlayerStatus.FOLD.getCode());
        handlerBO.getRunningData().setAmount(BigDecimal.ZERO);
        //创建action
        handlerBO.getActionList().add(playerActionHelper.buildAction(handlerBO.getGameDO(), handlerBO.getPlayerDO(),
                handlerBO.getTableDO(), BigDecimal.ZERO, null, handlerBO.getRunningData().getPlayerAction().getCode()));
    }

    protected void bet(HoldemActionHandlerBO handlerBO) {

        BigDecimal amount = this.calAmount(handlerBO);
        //更新运行时的金额
        handlerBO.getRunningData().setAmount(amount);

        if (HoldemPlayerAction.ALL_IN.equals(handlerBO.getRunningData().getPlayerAction())) {
            handlerBO.getRelationDO().setBizPlayerStatus(BizPlayerStatus.ALL_IN.getCode());
        }

        //加注需要更新当前加注的金额
        if (HoldemPlayerAction.RAISE.equals(handlerBO.getRunningData().getPlayerAction())) {
            handlerBO.getGameBO().setCurrentRaise(amount);
        }
        //玩家当前注额
        handlerBO.getPlayerBO().setCurrentBet(handlerBO.getPlayerBO().getCurrentBet().add(amount));
        //玩家剩余可用带入金额
        handlerBO.getPlayerDO().setChipAmount(handlerBO.getPlayerDO().getChipAmount().subtract(amount));
        //当前奖池金额
        handlerBO.getGameBO().setPot(handlerBO.getGameBO().getPot().add(amount));
        //当前奖池最大注额
        if (handlerBO.getGameBO().getCurrentBetAmount().compareTo(handlerBO.getPlayerBO().getCurrentBet()) < 0) {
            handlerBO.getGameBO().setCurrentBetAmount(handlerBO.getPlayerBO().getCurrentBet()); //更新当前最大注额
            handlerBO.getGameBO().setNextRoundStartSeatNo(handlerBO.getRelationDO().getSeatNo());
            //已经更改过下一轮座位，
            handlerBO.getRunningData().setChangeNextRoundStart(true);
        }
        //创建action
        handlerBO.getActionList().add(playerActionHelper.buildAction(handlerBO.getGameDO(), handlerBO.getPlayerDO(),
                handlerBO.getTableDO(), amount, null, handlerBO.getRunningData().getPlayerAction().getCode()));
    }

    private BigDecimal calAmount(HoldemActionHandlerBO handlerBO) {
        BigDecimal amount = handlerBO.getRunningData().getAmount();
        switch (handlerBO.getRunningData().getPlayerAction()) {
            case ANTE:
                amount = handlerBO.getTableRuleBO().getAnte();
                break;
            case GUN:
                amount = handlerBO.getTableRuleBO().getGunAmount();
                break;
            case BET_SMALL_BLIND:
                amount = handlerBO.getTableRuleBO().getSmallBlindAmount();
                break;
            case BET_BIG_BLIND:
                amount = handlerBO.getTableRuleBO().getBigBlindAmount();
                break;
            case CALL:
                amount = handlerBO.getGameBO().getCurrentBetAmount().subtract(handlerBO.getPlayerBO().getCurrentBet());
                break;
            case ALL_IN:
                amount = handlerBO.getPlayerDO().getChipAmount();
                break;
        }
        return amount;
    }

    public HoldemNextActionVO buildHoldemNextActionVO(HoldemActionHandlerBO handlerBO, Integer nextSeatNo) {

        List<GamePlayerRelationDO> activePlayers = handlerBO.activityRelationList();

        GamePlayerRelationDO nextPlayerRelation = activePlayers.stream().filter(player -> player.getSeatNo().equals(nextSeatNo))
                .findFirst().orElse(null);

        if (null == nextPlayerRelation) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }

        PlayerDO nextPlayer = handlerBO.getPlayerList().stream().filter(play -> play.getId().equals(nextPlayerRelation.getPlayerId()))
                .findFirst().orElse(null);
        if (null == nextPlayer) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.SERVER_ERROR);
        }

        HoldemNextActionVO nextActionVO = new HoldemNextActionVO();
        nextActionVO.setPlayerId(nextPlayer.getId());
        nextActionVO.setSeatNo(nextPlayer.getSeatNo());
        BigDecimal chipAmount = nextPlayer.getChipAmount();
        //需要补充的注额
        HoldemGamePlayerBO playerBO = JSON.parseObject(nextPlayerRelation.getBizValue(), HoldemGamePlayerBO.class);
        BigDecimal needBet = handlerBO.getGameBO().getCurrentBetAmount().subtract(playerBO.getCurrentBet());

        List<Integer> acts = new ArrayList<>();
        acts.add(HoldemPlayerAction.FOLD.getCode());
        if (needBet.compareTo(BigDecimal.ZERO) <= 0) { //玩家当前注额足够
            acts.add(HoldemPlayerAction.CHECK.getCode());
            acts.add(HoldemPlayerAction.RAISE.getCode());
        } else {
            BigDecimal needRaise = handlerBO.getGameBO().getCurrentRaise().multiply(BigDecimal.valueOf(2)); //用户加注必须是前一用户加注金额的两倍
            if (chipAmount.compareTo(needBet) <= 0 || chipAmount.compareTo(needRaise) <= 0) { //所有的带入余额不足以跟注或加注，则需要ALL_IN
                acts.add(HoldemPlayerAction.ALL_IN.getCode());
            } else { //否则可以进行 跟注、加注
                acts.add(HoldemPlayerAction.CALL.getCode());
                acts.add(HoldemPlayerAction.RAISE.getCode());
            }
        }
        nextActionVO.setActs(acts);
        return nextActionVO;
    }

    private HoldemWssGameActionMsgVO buildHoldemWssGameActionMsgVO(HoldemActionHandlerBO handlerBO) {
        HoldemWssGameActionMsgVO gameAct = new HoldemWssGameActionMsgVO();
        gameAct.setPlayerId(handlerBO.getPlayerDO().getId());
        gameAct.setSeatNo(handlerBO.getPlayerDO().getSeatNo());
        gameAct.setAct(handlerBO.getRunningData().getPlayerAction().getCode());
        gameAct.setAmt(handlerBO.getRunningData().getAmount());
        gameAct.setAfterAmt(handlerBO.getPlayerDO().getChipAmount());
        return gameAct;
    }

    private void doIncr(HoldemActionHandlerBO handlerBO, Map<Long, PlayerDO> playerDOMap,
                        List<GameSettlementBO.GameWinnerInfo> winners) {
        if (IncrStatus.DONE.equalByCode(handlerBO.getGameBO().getIncrStatus())) {
            boolean isWinner = false;
            for (GameSettlementBO.GameWinnerInfo winner : winners) {
                if (winner.getPlayerId().equals(handlerBO.getGameBO().getIncrPlayerId())) {
                    isWinner = true;
                    break;
                }
            }
            log.info("结算，保险逻辑处理，playerId={}, isWinner={}", handlerBO.getGameBO().getIncrPlayerId(), isWinner);
            PlayerDO playerDO = playerDOMap.get(handlerBO.getGameBO().getIncrPlayerId());
            BigDecimal incrAmount = handlerBO.getGameBO().getIncrAmount();
            if (isWinner) {
                //没中，更新可用额度：剩余带入 = 当前带入 - 保险成本
                log.info("结算，保险逻辑处理，用户获胜，没有买中保险，直接扣除保险费，playerId={}, isWinner={}，curChipAmt={}, incrAmt={}",
                        handlerBO.getGameBO().getIncrPlayerId(), isWinner, playerDO.getChipAmount(), incrAmount);
                playerDO.setChipAmount(playerDO.getChipAmount().subtract(incrAmount));
            } else {
                BigDecimal odds = handlerBO.getGameBO().getIncrOdds();
                BigDecimal oddsAmt = incrAmount.multiply(odds);
                log.info("结算，保险逻辑处理，用户失败，买中保险，赔付，playerId={}, isWinner={}，curChipAmt={}, incrAmt={}, oddsAmt={}",
                        handlerBO.getGameBO().getIncrPlayerId(), isWinner, playerDO.getChipAmount(), incrAmount, oddsAmt);
                //买中，更新可用额度：剩余带入 = 当前带入 + 保险获利 - 保险成本
                playerDO.setChipAmount(playerDO.getChipAmount().add(oddsAmt).subtract(incrAmount));
            }
        }
    }

    private void doWinner(Map<Long, PlayerDO> playerDOMap,
                          List<GameSettlementBO.GameWinnerInfo> winners) {
        if (CollectionUtils.isNotEmpty(winners)) {
            for (GameSettlementBO.GameWinnerInfo winner : winners) {
                PlayerDO playerDO = playerDOMap.get(winner.getPlayerId());
                playerDO.setChipAmount(playerDO.getChipAmount().add(winner.getAmount()));
            }
        }
    }

    private void clearLeavePlayer(HoldemActionHandlerBO handlerBO) {
        List<PlayerDO> playerList = handlerBO.getPlayerList();
        //清理离场的player
        for (PlayerDO player : playerList) {
            if (!PlayerMarkStatus.LEAVE.equalByCode(player.getMarkStatus())) {
                continue;
            }
            HoldemTableActionMsgVO leaveMsg = holdemPlayerProcessor.playerLeave4CloseGame(handlerBO.getTableDO(), player);
            handlerBO.getRunningData().getWssVO().getTableActList().add(leaveMsg);
        }
    }

    private void doDividend(HoldemActionRuntimeBO runningData) {
        List<GameSettlementBO.DividendInfo> dividends = runningData.getWssVO().getSettlementBO().getDividends();
        if (CollectionUtils.isNotEmpty(dividends)) {
            for (GameSettlementBO.DividendInfo dividend : dividends) {
                dividendFacade.dividend(dividend.getWalletType(), dividend.getUserId(),
                        dividend.getAmount(), dividend.getDividendRate());
            }
        }
    }
}
