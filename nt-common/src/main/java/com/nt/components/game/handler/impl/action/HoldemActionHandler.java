package com.nt.components.game.handler.impl.action;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.DividendBizTypeEnum;
import com.nt.common.enums.game.*;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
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
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.model.bo.game.holdem.HoldemRewardPoolBO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerActionDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.utils.AsyncUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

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
    private TransactionTemplate transactionTemplate;

    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;

    @Resource
    private WssFacade wssFacade;

    @Resource
    private DividendFacade dividendFacade;

    @Resource
    private PlayerActionHelper playerActionHelper;

    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {
        //基础数据合法性校验
        this.baseGameDataCheck(handlerBO);
        //实际需要下注的金额
        BigDecimal realAmt = this.calAmount(handlerBO);
        if (realAmt.compareTo(handlerBO.getPlayerDO().getChipAmount()) > 0) {
            log.warn("op fail, balance not enough，gameId={}, playerId={}, act={}",
                    handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getPlayerAction());
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.ERROR_BET_AMOUNT);
        }
        if (null != handlerBO.getRunningData().getAmount() && handlerBO.getRunningData().getPlayerAction().isRaise()) {
            this.checkRaise(handlerBO);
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
        if (null != curAction && curAction.isPreAct()) {
            //前注逻辑，无需找下一个行动者。
            this.handlePreAct(handlerBO, curAction);
        } else {
            this.handlerNormalAct(handlerBO);
        }
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {

        List<PlayerDO> leavePlayers = null;

        if (GameStatus.CLOSE.equalByCode(handlerBO.getGameDO().getStatus())) {
            leavePlayers = this.doSettlement(handlerBO);
        } else {
            if (HoldemPlayerAction.FOLD.equals(handlerBO.getRunningData().getPlayerAction())) { //如果有用户弃牌，则强制刷DB
                handlerBO.getPlayerDO().setStatus(PlayerStatus.SIT_DOWN.getCode());
                gamingDataService.refresh(handlerBO, true);
            } else {
                gamingDataService.refresh(handlerBO, false);
            }
        }
        //WSS消息处理
        if (null != handlerBO.getRunningData().getWssVO() && CollectionUtils.isNotEmpty(handlerBO.getPlayerList())) {
            List<Long> extUserIds = CollectionUtils.isEmpty(leavePlayers) ? new ArrayList<>()
                    : leavePlayers.stream().map(PlayerDO::getUserId).collect(Collectors.toList());
            HoldemGameStageVO stageVO = handlerBO.getRunningData().getWssVO();
            // 发送基础消息
            wssFacade.send4HoldemWithExtUsers(handlerBO.getTableDO().getId(), extUserIds, stageVO);
            if (null != stageVO.getIncrAct()) {
                //保险动作超时缓存
                gameActionExpireCache.set(handlerBO.getGameDO().getId().toString(), stageVO.getIncrAct().getExpireMills(), INCR_EXPIRE_SECONDS);
                log.info("expire act -> save incr action expire cache for game, gameId={}", handlerBO.getGameDO().getId());
            } else if (null != stageVO.getNextAct()) {
                //保存动作超时缓存
                gameActionExpireCache.set(handlerBO.getGameDO().getId().toString(), stageVO.getNextAct().getExpireMills(), ACTION_EXPIRE_SECONDS);
                log.info("expire act -> save normal action expire cache for game, gameId={}", handlerBO.getGameDO().getId());
            }

        }
    }

    protected List<PlayerDO> doSettlement(HoldemActionHandlerBO handlerBO) {
        List<PlayerDO> leaveList = transactionTemplate.execute(transactionStatus -> {
            // 游戏结束 && 结算
            GameSettlementBO settlementBO = handlerBO.getRunningData().getWssVO().getSettlementBO();
            Map<Long, PlayerDO> playerDOMap = handlerBO.getPlayerList().stream().collect(Collectors.toMap(PlayerDO::getId, ply -> ply));
            List<GameSettlementBO.GameWinnerInfo> winners = settlementBO.getWinners();
            this.doWinner(playerDOMap, winners);
            //计算保险
            HoldemWssWinnerMsgVO winWssMsg = handlerBO.getRunningData().getWssVO().getWinAct();
            this.doIncr(handlerBO, playerDOMap, winWssMsg);
            //保位离场处理
            this.standUpPlayer(handlerBO);
            //离场处理
            List<PlayerDO> leavePlayers = this.clearLeavePlayer(handlerBO);
            this.doDividend(handlerBO);
            gamingDataService.refresh(handlerBO, true);
            return leavePlayers;
        });
        //统计
        AsyncUtils.execute(() -> this.doStat(handlerBO));
        return leaveList;
    }

    protected void doStat(HoldemActionHandlerBO handlerBO) {
        List<GameSettlementBO.GameWinnerInfo> winners = handlerBO.getRunningData().getWssVO().getSettlementBO().getWinners();
        List<Long> winnerPlayerIds = winners.stream().map(GameSettlementBO.GameWinnerInfo::getPlayerId).collect(Collectors.toList());
        for (GamePlayerRelationDO relationDO : handlerBO.getRelationList()) {
            holdemPlayerStatRepository.saveGameCountStat(relationDO.getAdminUserId(), relationDO.getTableId(), relationDO.getPlayerId(),
                    relationDO.getUserId(), relationDO.getWalletType(), 1, winnerPlayerIds.contains(relationDO.getPlayerId()) ? 1 : 0);
        }
        List<PlayerActionDO> actionDOList = playerActionHelper.listByGameId(handlerBO.getGameDO().getId());
        Map<Long, List<PlayerActionDO>> actionMap = CollectionUtils.isEmpty(actionDOList) ? new HashMap<>()
                : actionDOList.stream().collect(Collectors.groupingBy(PlayerActionDO::getPlayerId));
        actionMap.forEach((playerId, actionList) -> {
            int allIn = 0;
            int raise = 0;
            int smallBind = 0;
            int bigBind = 0;
            Long adminUserId = actionList.get(0).getAdminUserId();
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
                    holdemPlayerStatRepository.saveGameActStat(adminUserId, tableId, playerId, userId, walletType, smallBind, bigBind, allIn, raise);
                }
            }
        });
    }

    private void fold(HoldemActionHandlerBO handlerBO) {
        handlerBO.getRelationDO().setBizPlayerStatus(BizPlayerStatus.FOLD.getCode());
        handlerBO.getRunningData().setAmount(BigDecimal.ZERO);
        //内存中的业务数据需要刷到持久化对象再进行数据处理
        handlerBO.getGameDO().setBizValue(JSON.toJSONString(handlerBO.getGameBO()));
        handlerBO.getActionList().add(playerActionHelper.buildAction(handlerBO.getGameDO(), handlerBO.getPlayerDO(),
                handlerBO.getTableDO(), BigDecimal.ZERO, null, handlerBO.getRunningData().getPlayerAction().getCode()));
    }

    protected void bet(HoldemActionHandlerBO handlerBO) {
        BigDecimal amount = this.calAmount(handlerBO);
        handlerBO.getRunningData().setAmount(amount);
        if (HoldemPlayerAction.ALL_IN.equals(handlerBO.getRunningData().getPlayerAction())) {
            handlerBO.getRelationDO().setBizPlayerStatus(BizPlayerStatus.ALL_IN.getCode());
        }
        handlerBO.getPlayerBO().setCurrentBet(handlerBO.getPlayerBO().getCurrentBet().add(amount));
        handlerBO.getPlayerDO().setChipAmount(handlerBO.getPlayerDO().getChipAmount().subtract(amount));
        handlerBO.getGameBO().setPot(handlerBO.getGameBO().getPot().add(amount));
        if (handlerBO.getGameBO().getCurrentBetAmount().compareTo(handlerBO.getPlayerBO().getCurrentBet()) < 0) {
            handlerBO.getGameBO().setCurrentBetAmount(handlerBO.getPlayerBO().getCurrentBet()); //更新当前最大注额
            handlerBO.getGameBO().setNextRoundStartSeatNo(handlerBO.getRelationDO().getSeatNo());
            handlerBO.getRunningData().setChangeNextRoundStart(true);
        }
        //内存中的业务数据需要刷到持久化对象再进行数据处理
        handlerBO.getGameDO().setBizValue(JSON.toJSONString(handlerBO.getGameBO()));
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
            case RAISE:
                BigDecimal baseAmt = handlerBO.getGameBO().getCurrentBetAmount().subtract(handlerBO.getPlayerBO().getCurrentBet());
                if (baseAmt.compareTo(BigDecimal.ZERO) < 0) {
                    baseAmt = BigDecimal.ZERO;
                }
                amount = baseAmt.add(amount);
                break;
            case ALL_IN:
                amount = handlerBO.getPlayerDO().getChipAmount();
                break;
            default:
                amount = BigDecimal.ZERO;
        }
        return amount;
    }

    public static HoldemNextActionVO buildHoldemNextActionVO(HoldemActionHandlerBO handlerBO, Integer nextSeatNo) {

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
        HoldemGamePlayerBO playerBO = JSON.parseObject(nextPlayerRelation.getBizValue(), HoldemGamePlayerBO.class);
        BigDecimal needBet = handlerBO.getGameBO().getCurrentBetAmount().subtract(playerBO.getCurrentBet());
        //最小加注
        BigDecimal minRaise = handlerBO.getTableRuleBO().getMinRaiseAmount();
        //最大加注
        BigDecimal maxRaise = handlerBO.getTableRuleBO().getMaxRaiseAmount();
//        if (maxRaise.compareTo(handlerBO.getGameBO().getPot()) > 0) {
//            maxRaise = handlerBO.getGameBO().getPot();
//        }

        List<Integer> acts = new ArrayList<>();
        acts.add(HoldemPlayerAction.FOLD.getCode());
        if (needBet.compareTo(BigDecimal.ZERO) <= 0) { //玩家当前注额足够
            acts.add(HoldemPlayerAction.CHECK.getCode());
            acts.add(HoldemPlayerAction.RAISE.getCode());
            if (chipAmount.compareTo(maxRaise) <= 0) { //所有的带入余额不足以跟注或最大加注，则需要ALL_IN
                acts.add(HoldemPlayerAction.ALL_IN.getCode());
            }
        } else {
            BigDecimal maxTotalNeed = maxRaise.add(needBet);
            if (chipAmount.compareTo(needBet) <= 0 || chipAmount.compareTo(maxTotalNeed) <= 0) { //所有的带入余额不足以跟注或最大加注，则需要ALL_IN
                acts.add(HoldemPlayerAction.ALL_IN.getCode());
            }
            if (chipAmount.compareTo(needBet) > 0) {
                acts.add(HoldemPlayerAction.CALL.getCode());
                acts.add(HoldemPlayerAction.RAISE.getCode());
            }
        }
        if (acts.contains(HoldemPlayerAction.RAISE.getCode())) {
            nextActionVO.setRaises(buildRaiseItem(chipAmount, needBet, minRaise, maxRaise, handlerBO.getGameBO().getPot()));
        }
        if (acts.contains(HoldemPlayerAction.CALL.getCode())) {
            nextActionVO.setCallAmount(needBet);
        }
        nextActionVO.setActs(acts);
        nextActionVO.setExpireMills(System.currentTimeMillis() + (ACTION_EXPIRE_SECONDS * 1000));
        return nextActionVO;
    }

    private static List<HoldemNextActionVO.RaiseItem> buildRaiseItem(BigDecimal chipAmount, BigDecimal needBet, BigDecimal minRaise, BigDecimal maxRaise, BigDecimal pot) {
        List<HoldemNextActionVO.RaiseItem> resList = new ArrayList<>();
        BigDecimal leftAmt = chipAmount.subtract(needBet);
        BigDecimal raise1_3 = pot.multiply(BigDecimal.valueOf(0.33));
        resList.add(buildItem("1/3", leftAmt, raise1_3, minRaise, maxRaise));
        BigDecimal raise1_2 = pot.multiply(BigDecimal.valueOf(0.5));
        resList.add(buildItem("1/2", leftAmt, raise1_2, minRaise, maxRaise));
        BigDecimal raise2_3 = pot.multiply(BigDecimal.valueOf(0.66));
        resList.add(buildItem("2/3", leftAmt, raise2_3, minRaise, maxRaise));
        resList.add(buildItem("1", leftAmt, pot, minRaise, maxRaise));
        return resList;
    }

    private static HoldemNextActionVO.RaiseItem buildItem(String title, BigDecimal leftAmt, BigDecimal raiseAmt, BigDecimal minRaise, BigDecimal maxRaise) {
        HoldemNextActionVO.RaiseItem raiseItem = new HoldemNextActionVO.RaiseItem();
        raiseItem.setTitle(title);
        raiseItem.setAmt(raiseAmt);
        raiseItem.setEnable(leftAmt.compareTo(raiseAmt) > 0 && raiseAmt.compareTo(minRaise) >= 0 && raiseAmt.compareTo(maxRaise) <= 0);
        return raiseItem;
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

    private void doIncr(HoldemActionHandlerBO handlerBO, Map<Long, PlayerDO> playerDOMap, HoldemWssWinnerMsgVO winWssMsg) {
        Map<Long, HoldemWssWinnerMsgVO.WinnerInfo> wssWinInfoMap = CollectionUtils.isEmpty(winWssMsg.getWinners()) ?
                new HashMap<>() : winWssMsg.getWinners().stream().collect(Collectors.toMap(HoldemWssWinnerMsgVO.WinnerInfo::getPlayerId, win -> win));

        for (GamePlayerRelationDO relationDO : handlerBO.getRelationList()) {
            HoldemGamePlayerBO playerBO = JSON.parseObject(relationDO.getBizValue(), HoldemGamePlayerBO.class);

            HoldemWssWinnerMsgVO.WinnerInfo winnerInfo = wssWinInfoMap.get(relationDO.getPlayerId());
            HoldemWssWinnerMsgVO.WinnerInfo flopIncrWin = this.calPlayerIncrAmount(playerBO, playerBO.getFlopIncr(),
                    handlerBO.getGameBO(), playerDOMap.get(relationDO.getPlayerId()), winnerInfo, handlerBO.getRunningData().getWssVO().getPools());
            if (null != flopIncrWin) {
                winWssMsg.getIncrWins().add(flopIncrWin);
            }
            HoldemWssWinnerMsgVO.WinnerInfo riverIncrWin = this.calPlayerIncrAmount(playerBO, playerBO.getRiverIncr(),
                    handlerBO.getGameBO(), playerDOMap.get(relationDO.getPlayerId()), winnerInfo, handlerBO.getRunningData().getWssVO().getPools());
            if (null != riverIncrWin) {
                winWssMsg.getIncrWins().add(riverIncrWin);
            }
            //刷回数据
            relationDO.setBizValue(JSON.toJSONString(playerBO));
        }
    }

    private HoldemWssWinnerMsgVO.WinnerInfo calPlayerIncrAmount(HoldemGamePlayerBO playerBO, HoldemGamePlayerBO.Incr incr, HoldemGameBO gameBO,
                                                                PlayerDO playerDO, HoldemWssWinnerMsgVO.WinnerInfo wssWinnerInfo, List<HoldemRewardPoolBO> pools) {

        HoldemWssWinnerMsgVO.WinnerInfo incrWin = null;
        if (null != incr && (IncrStatus.MATCHED.equalByCode(incr.getIncrStatus()) || IncrStatus.NO_MATCHED.equalByCode(incr.getIncrStatus()))) {
            log.info("settlement，player buy incr，playerId={}, incrInfo={}", playerDO.getId(), JSON.toJSONString(incr));
            gameBO.setIncrPayAmount(gameBO.getIncrPayAmount().add(incr.getPayAmt()));
            playerDO.setChipAmount(playerDO.getChipAmount().subtract(incr.getPayAmt()));
            playerBO.setIncrPayAmount(playerBO.getIncrPayAmount().add(incr.getPayAmt()));
            if (IncrStatus.MATCHED.equalByCode(incr.getIncrStatus())) {
                gameBO.setOddsAmount(gameBO.getOddsAmount().add(incr.getOddsAmt()));
                playerDO.setChipAmount(playerDO.getChipAmount().add(incr.getOddsAmt()));
                playerBO.setIncrOddsAmount(playerBO.getIncrOddsAmount().add(incr.getOddsAmt()));
                log.info("settlement，player buy incr，and it matched, playerId={}, incrInfo={}", playerDO.getId(), JSON.toJSONString(incr));

                incrWin = new HoldemWssWinnerMsgVO.WinnerInfo();
                incrWin.setPlayerId(playerDO.getId());
                incrWin.setSeatNo(playerDO.getSeatNo());
                incrWin.setAmt(incr.getOddsAmt());
                incrWin.setAfterAmt(playerDO.getChipAmount());
            }
            //获胜金额wss扣除保险的支付费用
            if (null != wssWinnerInfo) {
                wssWinnerInfo.setAmt(wssWinnerInfo.getAmt().subtract(incr.getPayAmt()));
            }
            //纠正奖池玩家实际赢取金额
            this.fixPoolWinAmt(playerDO.getId(), incr, pools);

            log.info("settlement，player give up incr, playerId={}, incrInfo={}", playerDO.getId(), JSON.toJSONString(incr));
        }
        if (null != wssWinnerInfo) {
            //更新消息推送的最终余额
            wssWinnerInfo.setAfterAmt(playerDO.getChipAmount());
        }
        return incrWin;
    }

    private void fixPoolWinAmt(Long playerId, HoldemGamePlayerBO.Incr incr, List<HoldemRewardPoolBO> pools) {
        if (CollectionUtils.isNotEmpty(pools)) {
            return;
        }
        for (HoldemRewardPoolBO pool : pools) {
            if (pool.getPoolNo() != incr.getPoolNo() || CollectionUtils.isEmpty(pool.getPlayerWinList())) {
                continue;
            }
            log.info("fix pool win amount -> playerId={}, poolNo={}, incrPayAmt={}", playerId, pool.getPoolNo(), incr.getPayAmt());
            for (HoldemRewardPoolBO.PlayerWin playerWin : pool.getPlayerWinList()) {
                if (playerWin.getPlayerId().compareTo(playerId) == 0) {
                    playerWin.setAmount(playerWin.getAmount().subtract(incr.getPayAmt()));
                }
            }
        }
    }

    private void doWinner(Map<Long, PlayerDO> playerDOMap, List<GameSettlementBO.GameWinnerInfo> winners) {
        if (CollectionUtils.isNotEmpty(winners)) {
            for (GameSettlementBO.GameWinnerInfo winner : winners) {
                PlayerDO playerDO = playerDOMap.get(winner.getPlayerId());
                playerDO.setChipAmount(playerDO.getChipAmount().add(winner.getAmount()));
            }
        }
    }

    private List<PlayerDO> clearLeavePlayer(HoldemActionHandlerBO handlerBO) {
        List<PlayerDO> playerList = handlerBO.getPlayerList();
        //清理离场的player
        List<PlayerDO> leavePlayers = new ArrayList<>();
        for (PlayerDO player : playerList) {
            if (!PlayerMarkStatus.LEAVE.equalByCode(player.getMarkStatus())) {
                continue;
            }
            HoldemTableActionMsgVO leaveMsg = holdemPlayerProcessor.playerLeaveTemp(handlerBO.getTableDO(), player);
            handlerBO.getRunningData().getWssVO().getTableActList().add(leaveMsg);
            leavePlayers.add(player);
        }
        return leavePlayers;
    }

    private void standUpPlayer(HoldemActionHandlerBO handlerBO) {
        List<PlayerDO> playerList = handlerBO.getPlayerList();
        //清理离场的player
        for (PlayerDO player : playerList) {
            if (!PlayerMarkStatus.STAND_UP.equalByCode(player.getMarkStatus())) {
                continue;
            }
            HoldemTableActionMsgVO standUpMsg = holdemPlayerProcessor.standUp(player, false, false);
            handlerBO.getRunningData().getWssVO().getTableActList().add(standUpMsg);
        }
    }

    private void doDividend(HoldemActionHandlerBO handlerBO) {
        HoldemActionRuntimeBO runningData = handlerBO.getRunningData();
        List<GameSettlementBO.DividendInfo> dividends = runningData.getWssVO().getSettlementBO().getDividends();
        if (CollectionUtils.isNotEmpty(dividends)) {
            for (GameSettlementBO.DividendInfo dividend : dividends) {
                dividendFacade.dividend(DividendBizTypeEnum.GAME_HOLDEM,
                        handlerBO.getGameDO().getId().toString(), dividend.getWalletType(), dividend.getUserId(),
                        dividend.getAmount(), dividend.getDividendRate());
            }
        }
    }

    private void handlePreAct(HoldemActionHandlerBO handlerBO, HoldemPlayerAction curAction) {
        boolean buildNextAction;
        if (null != handlerBO.getTableRuleBO().getGunAmount() && BigDecimal.ZERO.compareTo(handlerBO.getTableRuleBO().getGunAmount()) < 0) {
            buildNextAction = HoldemPlayerAction.GUN.equals(curAction);
        } else {
            buildNextAction = HoldemPlayerAction.BET_BIG_BLIND.equals(curAction);
        }
        log.info("Init Game -> pre act, gameId={}, curAct={}, gameBo={}", handlerBO.getGameDO().getId(), curAction, JSON.toJSONString(handlerBO.getGameBO()));
        if (buildNextAction) {
            HoldemNextActionVO nextActionVO = buildHoldemNextActionVO(handlerBO, handlerBO.getGameBO().getCurSeatNo());
            handlerBO.getGameBO().setCurActs(nextActionVO.getActs());
            handlerBO.getRunningData().getWssVO().setNextAct(nextActionVO);
        }

    }

    private void handlerNormalAct(HoldemActionHandlerBO handlerBO) {
        handlerBO.getRunningData().getWssVO().setGameAct(this.buildHoldemWssGameActionMsgVO(handlerBO));
        List<GamePlayerRelationDO> activePlayers = handlerBO.getRelationList().stream().filter(relationDO -> !BizPlayerStatus.isFinalByCode(relationDO.getBizPlayerStatus()))
                .collect(Collectors.toList());
        Integer nextSeatNo = this.nextAvailableSeatNo(activePlayers.stream().map(GamePlayerRelationDO::getSeatNo).collect(Collectors.toList()),
                handlerBO.getGameBO().getCurSeatNo());
        //保存当前用户的动作座位
        handlerBO.getRunningData().setPreActSeatNo(handlerBO.getGameBO().getCurSeatNo());
        log.info("jump to next player seat no, gameId={}, curSeatNo={}, nextSeatNo={}", handlerBO.getGameDO().getId(), handlerBO.getGameBO().getCurSeatNo(), nextSeatNo);
        handlerBO.getGameBO().setCurSeatNo(nextSeatNo);

        if (nextSeatNo != -1) {
            HoldemNextActionVO nextActionVO = buildHoldemNextActionVO(handlerBO, nextSeatNo);
            handlerBO.getGameBO().setCurActs(nextActionVO.getActs());
            handlerBO.getRunningData().getWssVO().setNextAct(nextActionVO);
        }
    }

    private void baseGameDataCheck(HoldemActionHandlerBO handlerBO) {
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

        if (IncrStatus.BUYING.equalByCode(handlerBO.getGameBO().getIncrStatus())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INCUR_ROUND);
        }
    }

    private void checkRaise(HoldemActionHandlerBO handlerBO) {
//        if (handlerBO.getRunningData().getAmount().compareTo(handlerBO.getGameBO().getPot()) > 0) {
//            log.warn("op fail, raise amount can not gather than pot amount，gameId={}, playerId={}, raise={}, pot={}",
//                    handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getAmount(), handlerBO.getGameBO().getPot());
//            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
//        }

        if (handlerBO.getRunningData().getAmount().compareTo(handlerBO.getTableRuleBO().getMinRaiseAmount()) < 0) {
            log.warn("op fail, op amount is to less then min raise limit，gameId={}, playerId={}, act={}",
                    handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getPlayerAction());
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
        }

        if (handlerBO.getRunningData().getAmount().compareTo(handlerBO.getTableRuleBO().getMaxRaiseAmount()) > 0) {
            log.warn("op fail, op amount is to gather then max raise limit，gameId={}, playerId={}, act={}",
                    handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getRunningData().getPlayerAction());
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
        }
    }
}
