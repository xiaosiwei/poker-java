package com.nt.components.game.handler.impl.action;

import com.nt.common.cache.ActionExpireCache;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.game.*;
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
import com.nt.model.bo.game.ActionHandlerBO;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.HoldemActionRuntimeBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerRelationBO;
import com.nt.model.res.Holdem.HoldemNextActionVO;
import com.nt.model.res.Holdem.HoldemWssGameActionMsgVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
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
    private TableRepository tableRepository;

    @Resource
    private GameRepository gameRepository;

    @Resource
    private PlayerRepository playerRepository;

    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;

    @Resource
    private PlayerActionRepository playerActionRepository;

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

        HoldemNextActionVO nextActionVO = (HoldemNextActionVO) handlerBO.getNextAct();
        if (null != nextActionVO && !nextActionVO.getActs().contains(handlerBO.getRunningData().getPlayerAction().getCode())) {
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
            case RAISE:
            case ALL_IN:
                this.bet(handlerBO);
        }

        List<HoldemGamePlayerRelationBO> activePlayers = handlerBO.getRelationList().stream().filter(relationDO -> !BizPlayerStatus.isFinalByCode(relationDO.getBizPlayerStatus()))
                .collect(Collectors.toList());

        //下一个用户行为计算
        Integer nextSeatNo = this.nextAvailableSeatNo(activePlayers.stream().map(rela -> rela.getPlayerBO().getSeatNo()).collect(Collectors.toList()),
                handlerBO.getGameBO().getCurSeatNo());
        log.info("游戏动作位置流转到下一个位置, gameId={}, nextSeatNo={}", handlerBO.getGameDO().getId(), nextSeatNo);
        //更新下一个位置
        handlerBO.getGameBO().setCurSeatNo(nextSeatNo);

        HoldemPlayerAction curAction = handlerBO.getRunningData().getPlayerAction();
        //当前动作消息
        if (null != curAction && !curAction.isPreAct()) {
            handlerBO.getRunningData().getWssVO().setGameAct(this.buildHoldemWssGameActionMsgVO(handlerBO));
        }
        //下个动作消息
        if (nextSeatNo != -1) {
            if (null != curAction && (!curAction.isPreAct() || HoldemPlayerAction.BET_BIG_BLIND.equals(curAction))) {
                HoldemNextActionVO nextActionVO = this.buildHoldemNextActionVO(handlerBO, nextSeatNo);
                long expireMills = actionExpireCache.add(PlayerExpireAction.FOLD, handlerBO.getGameDO().getId(), nextActionVO.getPlayerId());
                nextActionVO.setExpireMills(expireMills);
                handlerBO.setNextAct(nextActionVO);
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
            this.update2DB(handlerBO);
        } else {
            //游戏未结束之前数据不入库
            gamingDataService.refreshCache(handlerBO);
        }
        //WSS消息处理
        if (null != handlerBO.getRunningData().getWssVO() && CollectionUtils.isNotEmpty(handlerBO.getPlayerList())) {
            // 发送基础消息
            wssFacade.send4HoldemByTableId(handlerBO.getTableDO().getId(), handlerBO.getRunningData().getWssVO());
            //发送离场消息
            if (CollectionUtils.isNotEmpty(handlerBO.getRunningData().getWssVO().getLeaveMsgList())) {
                for (HoldemWssMsgVO leaveMsg : handlerBO.getRunningData().getWssVO().getLeaveMsgList()) {
                    wssFacade.send4HoldemByTableId(handlerBO.getTableDO().getId(), leaveMsg);
                }
            }
        }
    }

    private void update2DB(HoldemActionHandlerBO handlerBO) {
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
            //刷基础数据到DB
            this.refreshData2DB(handlerBO.getGameDO().getId());
            //重置游戏等待时间
            playerReadyCache.resetBeginMatchMills(handlerBO.getTableDO().getId());
            //刷新缓存
            gamingDataService.refreshCache(handlerBO);
        });
    }

    private void fold(HoldemActionHandlerBO handlerBO) {
        handlerBO.getPlayerBO().setFolded(1);
        handlerBO.getRelationBO().setBizPlayerStatus(BizPlayerStatus.FOLD.getCode());
        //创建action
        handlerBO.getActionList().add(playerActionHelper.buildAction(handlerBO.getGameDO(), handlerBO.getPlayerDO(),
                handlerBO.getTableDO(), BigDecimal.ZERO, null, handlerBO.getRunningData().getPlayerAction().getCode()));
    }

    protected void bet(HoldemActionHandlerBO handlerBO) {

        BigDecimal amount = this.calAmount(handlerBO);

        if (HoldemPlayerAction.ALL_IN.equals(handlerBO.getRunningData().getPlayerAction())) {
            handlerBO.getRelationBO().setBizPlayerStatus(BizPlayerStatus.ALL_IN.getCode());
            handlerBO.getPlayerBO().setHasAllIn(1);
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
            handlerBO.getGameBO().setNextRoundStartSeatNo(handlerBO.getPlayerBO().getSeatNo());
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

        List<HoldemGamePlayerRelationBO> activePlayers = handlerBO.activityRelationList();

        HoldemGamePlayerRelationBO nextPlayerRelation = activePlayers.stream().filter(player -> player.getPlayerBO().getSeatNo().equals(nextSeatNo))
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
        BigDecimal needBet = handlerBO.getGameBO().getCurrentBetAmount().subtract(nextPlayerRelation.getPlayerBO().getCurrentBet());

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

    private void refreshData2DB(Long gameId) {
        ActionHandlerBO handlerBO = gamingDataService.getByGameId(gameId);
        //更新table
        tableRepository.updateById(handlerBO.getTableDO());
        //更新游戏
        gameRepository.updateById(handlerBO.getGameDO());
        //更新会员
        playerRepository.updateBatchById(handlerBO.getPlayerList());
        //更新relation
        List<GamePlayerRelationDO> relationDOList = handlerBO.getRelationList().stream().map(relaBO -> {
            GamePlayerRelationDO relationDO = new GamePlayerRelationDO();
            BeanUtils.copyProperties(relaBO, relationDO);
            return relationDO;
        }).collect(Collectors.toList());
        gamePlayerRelationRepository.updateBatchById(relationDOList);
        //创建动作
        if (CollectionUtils.isNotEmpty(handlerBO.getActionList())) {
            playerActionRepository.saveBatch(handlerBO.getActionList());
        }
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
            if (!isWinner) {
                //买中保险，则将保险获取的金额加入到带入金额
                PlayerDO playerDO = playerDOMap.get(handlerBO.getGameBO().getIncrPlayerId());
                BigDecimal incrAmount = handlerBO.getGameBO().getIncrAmount();
                BigDecimal odds = handlerBO.getGameBO().getIncrOdds();
                playerDO.setChipAmount(playerDO.getChipAmount().add(incrAmount.multiply(odds)));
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
        List<HoldemWssMsgVO> leaveMsgList = new ArrayList<>();
        for (PlayerDO player : playerList) {
            if (!PlayerMarkStatus.LEAVE.equalByCode(player.getMarkStatus())) {
                continue;
            }
            HoldemWssMsgVO leaveMsg = holdemPlayerProcessor.playerLeave4CloseGame(handlerBO.getTableDO(), player);
            // 清理 游戏|业务数据
            player.clearBiz();
            player.setMarkStatus(PlayerMarkStatus.NORMAL.getCode());
            player.setStatus(PlayerStatus.LEAVE.getCode());
            // 清理金额
            player.setChipAmount(BigDecimal.ZERO);
            player.setTotalChipAmount(BigDecimal.ZERO);
            if (null != leaveMsg) {
                leaveMsgList.add(leaveMsg);
            }
        }
        handlerBO.getRunningData().getWssVO().setLeaveMsgList(leaveMsgList);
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
