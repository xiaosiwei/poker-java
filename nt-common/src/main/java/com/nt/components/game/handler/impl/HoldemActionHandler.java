package com.nt.components.game.handler.impl;

import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.components.game.handler.ActionHandler;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerRelationBO;
import com.nt.model.res.Holdem.HoldemNextActionVO;
import com.nt.model.res.Holdem.HoldemWssGameActionMsgVO;
import com.nt.repository.game.domain.PlayerDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemActionHandler extends ActionHandler<HoldemActionHandlerBO> {


    @Override
    public boolean preHandler(HoldemActionHandlerBO handlerBO) {
        //前注是所有人都需要下的
        if (handlerBO.getPlayerAction().isPreAct()) {
            return true;
        }

        HoldemNextActionVO nextActionVO = (HoldemNextActionVO) handlerBO.getNextActionVO();
        if (null != nextActionVO && !nextActionVO.getActs().contains(handlerBO.getPlayerAction().getCode())) {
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

        if (null != handlerBO.getAmount() && handlerBO.getPlayerAction().isSelfDefAmtAct()) {
            if (handlerBO.getAmount().compareTo(handlerBO.getPlayerDO().getChipAmount()) > 0) {
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.ERROR_BET_AMOUNT);
            }

            BigDecimal minBetAmount = handlerBO.getGameBO().getCurrentBetAmount().subtract(handlerBO.getPlayerBO().getCurrentBet());
            if (handlerBO.getAmount().compareTo(minBetAmount) < 0) {
                log.warn("当前玩家操作金额低于最小跟注金额，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
            }

            if (handlerBO.getAmount().compareTo(handlerBO.getGameBO().getCurrentRaise().multiply(BigDecimal.valueOf(2))) < 0) {
                log.warn("当前玩家加注金额小于当前注额的两倍，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
            }

            if (handlerBO.getAmount().compareTo(handlerBO.getTableRuleBO().getMinRaiseAmount()) < 0) {
                log.warn("当前玩家加注金额小于最小加注金额，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
            }

            if (handlerBO.getAmount().compareTo(handlerBO.getTableRuleBO().getMaxRaiseAmount()) > 0) {
                log.warn("当前玩家加注金额超过最大加注金额，无法操作，gameId={}, playerId={}, act={}",
                        handlerBO.getGameDO().getId(), handlerBO.getPlayerDO().getId(), handlerBO.getPlayerAction());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.INVALID_ACTION);
            }
        }
        return true;
    }

    @Override
    public void handleAction(HoldemActionHandlerBO handlerBO) {

        switch (handlerBO.getPlayerAction()) {
            case FOLD:
                this.fold(handlerBO);
                break;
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

        //当前动作消息
        if (null != handlerBO.getPlayerAction()) {
            handlerBO.getWssVO().setGameAct(this.buildHoldemWssGameActionMsgVO(handlerBO));
        }
        //下个动作消息
        if (nextSeatNo != -1) {
            HoldemNextActionVO nextActionVO = this.buildHoldemNextActionVO(handlerBO, nextSeatNo);
            handlerBO.getWssVO().setNextAct(nextActionVO);
        }
    }

    @Override
    public void afterHandler(HoldemActionHandlerBO handlerBO) {

    }

    private void fold(HoldemActionHandlerBO handlerBO) {
        handlerBO.getPlayerBO().setFolded(1);
        handlerBO.getRelationBO().setBizPlayerStatus(BizPlayerStatus.FOLD.getCode());
    }

    private void bet(HoldemActionHandlerBO handlerBO) {

        BigDecimal amount = this.calAmount(handlerBO);

        if (HoldemPlayerAction.ALL_IN.equals(handlerBO.getPlayerAction())) {
            handlerBO.getRelationBO().setBizPlayerStatus(BizPlayerStatus.ALL_IN.getCode());
            handlerBO.getPlayerBO().setHasAllIn(1);
        }

        //加注需要更新当前加注的金额
        if (HoldemPlayerAction.RAISE.equals(handlerBO.getPlayerAction())) {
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
            handlerBO.setChangeNextRoundStart(true);
        }
    }

    private BigDecimal calAmount(HoldemActionHandlerBO handlerBO) {
        BigDecimal amount = handlerBO.getAmount();
        switch (handlerBO.getPlayerAction()) {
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
        gameAct.setAct(handlerBO.getPlayerAction().getCode());
        gameAct.setAmt(handlerBO.getAmount());
        gameAct.setAfterAmt(handlerBO.getPlayerDO().getChipAmount());
        return gameAct;
    }
}
