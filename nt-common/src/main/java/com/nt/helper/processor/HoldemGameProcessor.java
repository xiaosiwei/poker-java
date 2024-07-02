package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.BizPlayerStatus;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.GameHelper;
import com.nt.model.bo.PlayerActionBO;
import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.model.bo.game.holdem.*;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.utils.AssertUtils;
import com.nt.utils.HandEvaluator;
import com.nt.utils.JacksonUtils;
import com.nt.utils.PokerHand;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemGameProcessor implements IGameProcessor {
    @Resource
    private GameRepository gameRepository;
    @Resource
    private TableRepository tableRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private TableRuleRepository tableRuleRepository;
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;
    @Resource
    private PlayerActionRepository playerActionRepository;
    @Resource
    private GameHelper gameHelper;
    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;


    public HoldemGameResVO buildGameRes(Long gameId) {
        GameDO gameDO = gameRepository.getById(gameId);
        return null == gameDO ? null : buildGameRes(gameDO);
    }

    public HoldemGameResVO buildGameRes(GameDO gameDO) {
        HoldemGameResVO result = new HoldemGameResVO();
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        BeanUtils.copyProperties(gameBO, result);
        result.setTableId(gameDO.getTableId());
        result.setStatus(gameDO.getStatus());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public HoldemWssMsgVO startGame(TableDO tableDO, HoldemTableRuleResVO tableRuleResVO, List<PlayerDO> playerList) {
        HoldemGameResVO lastGame = buildGameRes(tableDO.getGameId());// 上一场游戏信息
        HoldemGameBO gameBO = initGameBO(lastGame, playerList);
        //创建游戏
        GameDO newGame = new GameDO();
        newGame.setAdminUserId(tableDO.getAdminUserId());
        newGame.setTableId(tableDO.getId());
        newGame.setWalletType(tableDO.getWalletType());
        newGame.setStatus(GameStatus.RUNNING.getCode());
        newGame.setBizValue(JacksonUtils.toJsonString(gameBO));
        gameRepository.save(newGame);
        //更新桌子状态
        TableDO update = new TableDO();
        update.setId(tableDO.getId());
        update.setStatus(TableStatus.RUNNING.getCode());
        update.setGameRound(tableDO.getGameRound() + 1);
        tableRepository.updateById(update);
        // 初始化玩家: 模拟玩家投注，前注、大小盲
        holdemPlayerProcessor.initGamePlayers(newGame, playerList, tableRuleResVO, gameBO);
        // 构建游戏消息
        HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
        msgVO.setStartGame(true);
        return msgVO;
    }

    /**
     * 关闭游戏、结算，并返回BO
     *
     * @param gameDO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Throwable.class)
    public GameSettlementBO doSettlement(GameDO gameDO) {
        List<PlayerActionBO<HoldemPlayerActionBO>> actionList = playerActionRepository.listBOByGameId(gameDO.getId(), HoldemPlayerActionBO.class);
        List<HoldemGameRewardPoolBO> rewardList = this.calculateRewardPool(gameDO, actionList);
        return this.doReward(gameDO, rewardList);
    }

    private GameSettlementBO doReward(GameDO gameDO, List<HoldemGameRewardPoolBO> rewardList) {

        GameSettlementBO settlementBO = new GameSettlementBO();

        //计算应该分红的金额
        TableDO tableDO = tableRepository.getById(gameDO.getTableId());
        TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
        Map<Long, BigDecimal> chipAmountMap = new HashMap<>();
        for (HoldemGameRewardPoolBO rewardPoolBO : rewardList) {
            rewardPoolBO.getAmountMap().forEach((playerId, amount) -> {
                if (chipAmountMap.containsKey(playerId)) {
                    chipAmountMap.put(playerId, chipAmountMap.get(playerId).add(amount));
                } else {
                    chipAmountMap.put(playerId, amount);
                }
            });
        }
        Map<Long, BigDecimal> dividendMap = this.calculateDividend(tableRuleDO, gameDO, chipAmountMap);
        //分红按照比例分摊到每个池子(HoldemGameRewardPoolBO.dividendAmount)
        for (HoldemGameRewardPoolBO rewardPoolBO : rewardList) {
            rewardPoolBO.getAmountMap().forEach((playerId, amount) -> {
                BigDecimal totalDividend = dividendMap.get(playerId);
                if (null != totalDividend) {
                    BigDecimal totalAmount = chipAmountMap.get(playerId);
                    //分红金额求和
                    BigDecimal dividend = amount.divide(totalAmount, 4, RoundingMode.UP)
                            .multiply(totalDividend);
                    rewardPoolBO.setDividendAmount(rewardPoolBO.getDividendAmount().add(dividend));
                }
            });
        }

        Map<Long, BigDecimal> winnerAmountMap = new HashMap<>();

        for (HoldemGameRewardPoolBO rewardPoolBO : rewardList) {
            List<Long> winnerPlayerIds = rewardPoolBO.getWinnerPlayerIds();
            //平均奖励金额
            BigDecimal avgAmount = rewardPoolBO.getAmount().subtract(rewardPoolBO.getDividendAmount())
                    .divide(BigDecimal.valueOf(winnerPlayerIds.size()), 4, RoundingMode.DOWN);
            for (Long playerId : winnerPlayerIds) {
                if (winnerAmountMap.containsKey(playerId)) {
                    winnerAmountMap.put(playerId, winnerAmountMap.get(playerId).add(avgAmount));
                } else {
                    winnerAmountMap.put(playerId, avgAmount);
                }
            }
        }
        //记录胜者以及金额
        winnerAmountMap.forEach((playerId, amount) -> {
            settlementBO.getWinners().add(GameSettlementBO.GameWinnerInfo.builder()
                    .amount(amount)
                    .playerId(playerId)
                    .build());
        });
        List<PlayerDO> playerList = playerRepository.listByIds(dividendMap.keySet());
        // playerId -> userId
        Map<Long, PlayerDO> playerIdUserIdMap = CollectionUtils.isEmpty(playerList) ? new HashMap<>()
                : playerList.stream().collect(Collectors.toMap(PlayerDO::getId, player -> player));
        dividendMap.forEach((playerId, amount) -> {
            Long userId = playerIdUserIdMap.get(playerId).getUserId();
            settlementBO.getDividends().add(GameSettlementBO.DividendInfo.builder()
                    .dividendRate(tableRuleDO.getDividendRate())
                    .userId(userId)
                    .walletType(WalletTypeEnum.byCode(tableRuleDO.getWalletType()))
                    .amount(amount)
                    .build());
        });
        return settlementBO;
    }

    private List<HoldemGameRewardPoolBO> calculateRewardPool(GameDO gameDO, List<PlayerActionBO<HoldemPlayerActionBO>> actionList) {
        //玩家本局对局结算情况
        List<HoldemGamePlayerResBO> playerResList = this.calculate(actionList);

        List<HoldemGameRewardPoolBO> resList = new ArrayList<>();
        int poolNo = 1;
        while (true) {
            HoldemGameRewardPoolBO poolBO = new HoldemGameRewardPoolBO();
            poolBO.setPoolNo(++poolNo);
            HoldemGameRewardPoolBO rewardPoolBO = this.calculateRewardPool(playerResList, poolBO);
            if (null == rewardPoolBO) {
                break;
            }
            resList.add(rewardPoolBO);
        }
        //计算出胜利者
        this.calculateWinner(gameDO, resList);
        return resList;
    }

    private void calculateWinner(GameDO gameDO, List<HoldemGameRewardPoolBO> resList) {
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);

        List<GamePlayerRelationDO> relationDOList = gamePlayerRelationRepository.listByGameId(gameDO.getId());
        //没弃牌的玩家
        relationDOList = relationDOList.stream()
                .filter(rela -> !rela.getBizPlayerStatus().equals(BizPlayerStatus.FOLD.getCode()))
                .collect(Collectors.toList());
        Map<Long, GamePlayerRelationDO> relationDOMap = relationDOList.stream().collect(Collectors.toMap(GamePlayerRelationDO::getPlayerId, play -> play));

        HandEvaluator evaluator = new HandEvaluator();

        for (HoldemGameRewardPoolBO rewardPoolBO : resList) {
            if (rewardPoolBO.getPlayerIds().size() == 1) {
                rewardPoolBO.setWinnerPlayerIds(rewardPoolBO.getPlayerIds());
            } else {
                Set<Long> winners = new HashSet<>();
                HoldemPlayerBO playerBO = JacksonUtils.parseObject(relationDOMap.get(rewardPoolBO.getPlayerIds().get(0)).getBizValue(), HoldemPlayerBO.class);
                PokerHand maxHand = evaluator.evaluateHand(playerBO.getHoldCards(), gameBO.getCommunityCards());
                winners.add(rewardPoolBO.getPlayerIds().get(0));
                for (int i = 1; i < rewardPoolBO.getPlayerIds().size(); i++) {
                    GamePlayerRelationDO relationDO = relationDOMap.get(rewardPoolBO.getPlayerIds().get(i));
                    playerBO = JacksonUtils.parseObject(relationDO.getBizValue(), HoldemPlayerBO.class);
                    PokerHand curHand = evaluator.evaluateHand(playerBO.getHoldCards(), gameBO.getCommunityCards());
                    int res = maxHand.compareTo(curHand);
                    if (res == 0) {
                        winners.add(relationDO.getPlayerId());
                    } else if (res < 0) {
                        winners.clear();
                        winners.add(relationDO.getPlayerId());
                        maxHand = curHand;
                    }
                }
                rewardPoolBO.setWinnerPlayerIds(new ArrayList<>(winners));
            }
        }
    }

    private HoldemGameRewardPoolBO calculateRewardPool(List<HoldemGamePlayerResBO> playerResList, HoldemGameRewardPoolBO poolBO) {
        log.info("Game Close -> 比赛结果计, playerResList={}, poolBO={}", JSON.toJSONString(playerResList), JSON.toJSONString(poolBO));
        //只处理金额大于0的数据
        List<HoldemGamePlayerResBO> validList = playerResList.stream()
                .filter(bo -> bo.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());

        if (validList.isEmpty()) { //已经处理完成
            return null;
        }
        //金额从小到大排序
        validList.sort(Comparator.comparing(HoldemGamePlayerResBO::getAmount));
        BigDecimal avgAmount = validList.get(0).getAmount();

        for (HoldemGamePlayerResBO playerRes : validList) {
            if (!playerRes.getIsFold()) { //玩家没有弃牌
                poolBO.getPlayerIds().add(playerRes.getPlayerId());
            }
            //更新奖池金额
            poolBO.setAmount(poolBO.getAmount().add(avgAmount));
            //更新奖池中投注金额
            BigDecimal chipAmount = poolBO.getAmountMap().get(playerRes.getPlayerId());
            chipAmount = chipAmount == null ? BigDecimal.ZERO : chipAmount;
            poolBO.getAmountMap().put(playerRes.getPlayerId(), chipAmount.add(avgAmount));
            //更近原始统计数据金额
            playerRes.setAmount(playerRes.getAmount().subtract(avgAmount));
        }

        // 没有参与比拼，则继续合并到下面的奖池
        while (CollectionUtils.isEmpty(poolBO.getPlayerIds())) {
            log.info("Game Close -> 当前轮次没有找到参与者,继续计算 playerResList={}, poolBO={}", JSON.toJSONString(playerResList), JSON.toJSONString(poolBO));
            this.calculateRewardPool(playerResList, poolBO);
        }
        return poolBO;
    }

    private Map<Long, BigDecimal> calculateDividend(TableRuleDO tableRuleDO, GameDO gameDO, Map<Long, BigDecimal> chipAmountMap) {
        log.info("Game Close -> 计算分红，当前桌子规则配置：dividendRate={}, maxDividendAmount={}", tableRuleDO.getDividendRate(), tableRuleDO.getMaxDividendAmount());
        Map<Long, BigDecimal> dividendMap = new HashMap<>();
        Integer playerNum = gamePlayerRelationRepository.countByGameId(gameDO.getId());
        Map<Integer, BigDecimal> maxDividendMap = JacksonUtils.parseMap(tableRuleDO.getMaxDividendAmount(), Integer.class, BigDecimal.class);
        BigDecimal maxDividendAmount = maxDividendMap.get(playerNum);
        chipAmountMap.forEach((buyerId, amount) -> {
            BigDecimal dividendAmount = amount.multiply(tableRuleDO.getDividendRate());
            dividendAmount = dividendAmount.compareTo(maxDividendAmount) > 0 ? maxDividendAmount : dividendAmount;
            dividendMap.put(buyerId, dividendAmount);
        });
        log.info("Game Close -> 计算分红，计算结果：dividendRate={}, maxDividendAmount={}， devidendRes={}",
                tableRuleDO.getDividendRate(), tableRuleDO.getMaxDividendAmount(), JSON.toJSONString(dividendMap));
        return dividendMap;
    }

    private List<HoldemGamePlayerResBO> calculate(List<PlayerActionBO<HoldemPlayerActionBO>> actionList) {
        Map<Long, HoldemGamePlayerResBO> resMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(actionList)) {
            for (PlayerActionBO<HoldemPlayerActionBO> action : actionList) {
                BigDecimal opChipAmount = null == action.getOpChipAmount() ? BigDecimal.ZERO : action.getOpChipAmount();
                HoldemGamePlayerResBO resBO = resMap.get(action.getPlayerId());
                if (null != resBO) {
                    if (HoldemPlayerAction.FOLD.equalByCode(action.getActionBO().getAction())) {
                        resBO.setIsFold(true);
                    }
                    resBO.setAmount(resBO.getAmount().add(opChipAmount));
                } else {
                    resMap.put(action.getPlayerId(), HoldemGamePlayerResBO.builder()
                            .isFold(HoldemPlayerAction.FOLD.equalByCode(action.getActionBO().getAction()))
                            .playerId(action.getPlayerId())
                            .amount(opChipAmount)
                            .build());
                }
            }
        }
        log.info("Game Close -> 当前玩家结果计算为:{}", JSON.toJSONString(resMap));
        return new ArrayList<>(resMap.values());
    }

    /**
     * 初始化庄家、小盲、大盲、枪口位置
     */
    private HoldemGameBO initGameBO(HoldemGameResVO lastGame, List<PlayerDO> tablePlayers) {
        HoldemGameBO gameBO = new HoldemGameBO();
        gameBO.setDeck(initializeDeck());
        gameBO.setOriginDeck(gameBO.getDeck());
        gameBO.setCommunityCards(Lists.newArrayList());
        gameBO.setPot(BigDecimal.ZERO);
        gameBO.setCurrentStage(HoldemGameStage.PREFLOP.getCode());
        gameBO.setWinnerPlayerId(-1L);
        List<Integer> existSeatNos = tablePlayers.stream().map(PlayerDO::getSeatNo).collect(Collectors.toList());
        gameBO.setDealerPosition(nextAvailableSeatNo(existSeatNos, 0));
        // 如果上一场游戏不为空，则重新调整庄家位置
        gameBO.setDealerPosition(nextAvailableSeatNo(existSeatNos, lastGame == null ? 0 : lastGame.getDealerPosition()));
        gameBO.setSmallBlindPosition(nextAvailableSeatNo(existSeatNos, lastGame == null ? 1 : lastGame.getDealerPosition()));
        gameBO.setBigBlindPosition(nextAvailableSeatNo(existSeatNos, lastGame == null ? 2 : lastGame.getSmallBlindPosition()));
        gameBO.setGunPosition(nextAvailableSeatNo(existSeatNos, lastGame == null ? 3 : lastGame.getBigBlindPosition()));
        gameBO.setCurSeatNo(gameBO.getSmallBlindPosition());
        gameBO.setNextRoundStartSeatNo(gameBO.getBigBlindPosition()); //默认下轮开始位置为大盲位置
        return gameBO;
    }

    private Integer nextAvailableSeatNo(List<Integer> seatNos, Integer curSeatNo) {
        int size = seatNos.size();
        AssertUtils.isTrue(size > 1, IResponseStatusMsg.APIEnum.GAME_START_ERROR);
        Integer result = curSeatNo;
        while (true) {
            result = (result + 1) % 8 + 1;
            if (seatNos.contains(result)) {
                return result;
            }
        }
    }

    private List<Card> initializeDeck() {
        List<Card> deck = new ArrayList<>();
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                deck.add(new Card(rank, suit));
            }
        }

        // 打乱牌组
        Collections.shuffle(deck);
        return deck;
    }

    /**
     * 翻转阶段
     * 1. 如果只有一个人，就结束游戏，等待结算
     * 2. 当所有未fold和未掉线的人下注一样，就翻转到下一个阶段
     */
    public HoldemGameStageVO advanceGameStage(PlayerDO playerDO, GameDO gameDO, HoldemGameBO gameBO) {
        List<HoldemPlayerResVO> playerResVOS = holdemPlayerProcessor.listPlayerResByGameId(gameDO.getId());
        //活跃用户为：未进行FOLD & 未ALL-IN
        List<HoldemPlayerResVO> activePlayers = playerResVOS.stream()
                .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getFolded()))
                .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getHasAllIn()))
                .collect(Collectors.toList());
        HoldemGameStageVO wssMsgVO = new HoldemGameStageVO();
        //关闭游戏 & 结算 & 保险 & WSS 消息通知
        if (this.needClose(gameDO, gameBO, activePlayers)) {
            log.info("游戏已经达到关闭的条件，gameId={}", gameDO.getId());
            //座位号更新为 -1 ，代表没有下一个
            gameBO.setCurSeatNo(-1);
            //保险条件判断
            if (this.toIncr(gameDO, gameBO, wssMsgVO, playerResVOS)) {
                return wssMsgVO;
            }
            //没有到达河牌阶段，直接无脑翻转
            while (!HoldemGameStage.RIVER.equalByCode(gameBO.getCurrentStage())) {
                this.toNextStage(gameDO, gameBO, wssMsgVO);
                log.info("游戏达到关闭条件，轮次开始自动翻转，gameId={}, stage:{}", gameDO.getId(), gameBO.getCurrentStage());
            }
            log.info("游戏已经到达河牌阶段，进行结算，gameId={}", gameDO.getId());
            this.doSettlement(gameDO, wssMsgVO, playerResVOS);
            return wssMsgVO;
        } else {
            //下一个用户行为计算
            Integer nextSeatNo = this.nextActPlayerSeatNo(activePlayers, playerDO.getSeatNo());
            log.info("游戏动作位置流转到下一个位置, gameId={}, nextSeatNo={}", gameDO.getId(), nextSeatNo);
            //更新下一个位置
            gameBO.setCurSeatNo(nextSeatNo);
            HoldemNextActionVO nextActionVO = this.buildHoldemNextActionVO(gameBO, activePlayers, nextSeatNo);
            wssMsgVO.setNextAct(nextActionVO);
        }

        if (this.needToNextStage(gameDO.getId(), gameBO, activePlayers)) {
            log.info("游戏进入下一个阶段，进行结算，gameId={}", gameDO.getId());
            this.toNextStage(gameDO, gameBO, wssMsgVO);
        }
        return wssMsgVO;
    }

    private boolean toIncr(GameDO gameDO, HoldemGameBO gameBO, HoldemGameStageVO wssMsgVO, List<HoldemPlayerResVO> playerResVOS) {
        IncrStatus incrStatus = this.needIncr(gameBO, playerResVOS);
        gameBO.setIncrStatus(incrStatus.getCode());
        if (incrStatus.equals(IncrStatus.BUYING)) {
            log.info("游戏已经达购买保险的条件，gameId={}", gameDO.getId());
            HoldemIncrActionVO incrActionVO = this.buildHoldemIncrActionVO(gameBO, playerResVOS);
            wssMsgVO.setIncrAct(incrActionVO);
            //更新gameBO
            gameBO.setIncrOdds(incrActionVO.getOdds());
            gameBO.setIncrPlayerId(incrActionVO.getPlayerId());
            gameBO.setIncrAmount(incrActionVO.getIncrAmount());
            gameDO.setBizValue(JSON.toJSONString(gameBO));
            return true;
        }
        gameDO.setBizValue(JSON.toJSONString(gameBO));
        return false;
    }

    /**
     * 更改游戏状态为 CLOSE, 返回计算结果
     */
    private void doSettlement(GameDO gameDO, HoldemGameStageVO wssMsgVO, List<HoldemPlayerResVO> playerResVOS) {
        gameDO.setStatus(GameStatus.CLOSE.getCode());
        GameSettlementBO settlementBO = gameHelper.doSettlement(gameDO);
        Map<Long, HoldemPlayerResVO> playerMap = playerResVOS.stream().collect(Collectors.toMap(HoldemPlayerResVO::getId, player -> player));
        HoldemWssWinnerMsgVO msgVO = new HoldemWssWinnerMsgVO();
        List<HoldemWssWinnerMsgVO.WinnerInfo> winners = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(settlementBO.getWinners())) {
            for (GameSettlementBO.GameWinnerInfo winner : settlementBO.getWinners()) {
                HoldemWssWinnerMsgVO.WinnerInfo winnerInfo = new HoldemWssWinnerMsgVO.WinnerInfo();
                winnerInfo.setAmt(winner.getAmount());
                winnerInfo.setPlayerId(winner.getPlayerId());
                winnerInfo.setSeatNo(playerMap.get(winner.getPlayerId()).getSeatNo());
                winners.add(winnerInfo);
            }
            msgVO.setWinners(winners);
        }
        //每个玩家的持牌情况
        msgVO.setPlayerCards(playerResVOS.stream().map(SimplePlayerCard::new).collect(Collectors.toList()));
        //写入结算信息
        wssMsgVO.setSettlementBO(settlementBO);
        wssMsgVO.setWinAct(msgVO);
    }

    public HoldemIncrActionVO buildHoldemIncrActionVO(HoldemGameBO gameBO, List<HoldemPlayerResVO> playerList) {
        List<HoldemPlayerResVO> unFoldPlayers = playerList.stream()
                .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getFolded()))
                .collect(Collectors.toList());

        HoldemIncrActionVO actionVO = new HoldemIncrActionVO();
        //获取胜利者
        HoldemPlayerResVO curWinner = this.selectWinner(unFoldPlayers, gameBO);
        actionVO.setPlayerId(curWinner.getId());
        actionVO.setSeatNo(curWinner.getSeatNo());
        actionVO.setIncrStatus(IncrStatus.BUYING.getCode());
        //所有未fold玩家持卡情况
        List<SimplePlayerCard> playerCards = unFoldPlayers.stream().map(SimplePlayerCard::new).collect(Collectors.toList());
        actionVO.setHandCards(playerCards);
        actionVO.setCommCards(gameBO.getCommunityCards());

        int slotsNum = 5 - gameBO.getCommunityCards().size();
        //outs
        Set<Card> outsSet = this.calculateOuts(gameBO, curWinner, slotsNum);
        //倒序
        List<Card> outs = new ArrayList<>(outsSet);
        outs.sort(Comparator.reverseOrder());
        actionVO.setOuts(outs);

        List<HoldemPlayerResVO> otherPlayer = new ArrayList<>(playerList);
        otherPlayer.removeAll(unFoldPlayers);

        List<Card> otherCards4Out = new ArrayList<>();
        List<Card> otherCards = new ArrayList<>();
        for (HoldemPlayerResVO other : otherPlayer) {
            for (Card holdCard : other.getHoldCards()) {
                if (outs.contains(holdCard)) {
                    otherCards4Out.add(holdCard);
                } else {
                    otherCards.add(holdCard);
                }
            }
        }
        otherCards4Out.sort(Comparator.reverseOrder());
        otherCards.sort(Comparator.reverseOrder());
        actionVO.setOtherCards(otherCards);
        actionVO.setOtherCards4Out(otherCards4Out);
        //设置赔率
        actionVO.setOdds(BigDecimal.valueOf(gameBO.getDeck().size())
                .divide(BigDecimal.valueOf(outs.size()), 4, RoundingMode.DOWN)
                .multiply(BigDecimal.valueOf(0.95))
                .subtract(BigDecimal.ONE));
        //整数返回，向上取整
        actionVO.setIncrAmount(curWinner.getCurrentBet().divide(actionVO.getOdds(), 0, RoundingMode.UP));
        return actionVO;
    }

    private Set<Card> calculateOuts(HoldemGameBO gameBO, HoldemPlayerResVO curWinner, int cardNum) {
        HandEvaluator evaluator = new HandEvaluator();
        //当前最大的手牌
        PokerHand curHand = evaluator.evaluateHand(curWinner.getHoldCards(), gameBO.getCommunityCards());

        Set<Card> outs = new HashSet<>();

        if (cardNum == 1) {
            for (int i = 0; i < gameBO.getDeck().size(); i++) {
                List<Card> tmpCards = new ArrayList<>(gameBO.getCommunityCards());
                tmpCards.add(gameBO.getDeck().get(i));
                PokerHand tmpHand = evaluator.evaluateHand(curWinner.getHoldCards(), tmpCards);
                if (tmpHand.compareTo(curHand) > 0) {
                    outs.add(gameBO.getDeck().get(i));
                }
            }
        }

        if (cardNum == 2) {
            for (int i = 0; i < gameBO.getDeck().size() - 1; i++) {
                for (int j = i + 1; j < gameBO.getDeck().size(); j++) {
                    List<Card> tmpCards = new ArrayList<>(gameBO.getCommunityCards());
                    tmpCards.add(gameBO.getDeck().get(i));
                    tmpCards.add(gameBO.getDeck().get(j));
                    PokerHand tmpHand = evaluator.evaluateHand(curWinner.getHoldCards(), tmpCards);
                    if (tmpHand.compareTo(curHand) > 0) {
                        outs.add(gameBO.getDeck().get(i));
                        outs.add(gameBO.getDeck().get(j));
                    }
                }
            }
        }
        return outs;
    }

    private HoldemPlayerResVO selectWinner(List<HoldemPlayerResVO> players, HoldemGameBO gameBO) {
        HandEvaluator evaluator = new HandEvaluator();
        PokerHand maxHand = evaluator.evaluateHand(players.get(0).getHoldCards(), gameBO.getCommunityCards());
        HoldemPlayerResVO winner = players.get(0);
        for (HoldemPlayerResVO player : players) {
            PokerHand curHand = evaluator.evaluateHand(player.getHoldCards(), gameBO.getCommunityCards());
            if (maxHand.compareTo(curHand) < 0) {
                maxHand = curHand;
                winner = player;
            }
        }
        return winner;
    }

    public HoldemNextActionVO buildHoldemNextActionVO(HoldemGameBO gameBO, List<HoldemPlayerResVO> activePlayers,
                                                      Integer nextSeatNo) {
        HoldemPlayerResVO nextPlayer = activePlayers.stream().filter(player -> player.getSeatNo().equals(nextSeatNo))
                .findFirst().get();
        HoldemNextActionVO nextActionVO = new HoldemNextActionVO();
        nextActionVO.setPlayerId(nextPlayer.getId());
        nextActionVO.setSeatNo(nextPlayer.getSeatNo());
        BigDecimal chipAmount = nextPlayer.getChipAmount();
        //需要补充的注额
        BigDecimal needBet = gameBO.getCurrentBetAmount().subtract(nextPlayer.getCurrentBet());
        List<Integer> acts = new ArrayList<>();
        acts.add(HoldemPlayerAction.FOLD.getCode());
        if (chipAmount.compareTo(needBet) <= 0) {
            acts.add(HoldemPlayerAction.ALL_IN.getCode());
        } else {
            acts.add(HoldemPlayerAction.RAISE.getCode());
            acts.add(HoldemPlayerAction.CALL.getCode());
            acts.add(HoldemPlayerAction.CHECK.getCode());
        }
        nextActionVO.setActs(acts);
        return nextActionVO;
    }

    /**
     * 下一个行动玩家座位号
     * 先去掉 fold，all in 玩家
     *
     * @return
     */
    private Integer nextActPlayerSeatNo(List<HoldemPlayerResVO> activePlayers, Integer curSeatNo) {
        List<Integer> actSeatNos = activePlayers.stream().map(HoldemPlayerResVO::getSeatNo).collect(Collectors.toList());
        log.info("下一个行动用户, 活跃座位号列表:{}", JSON.toJSONString(actSeatNos));
        if (CollectionUtils.isEmpty(actSeatNos)) {
            return -1;
        }
        int nextSeatNo = curSeatNo;
        while (true) {
            nextSeatNo = nextSeatNo % 8 + 1;
            log.info("下一个行动用户, 尝试选中座位号:{}", nextSeatNo);
            if (actSeatNos.contains(nextSeatNo)) {
                return nextSeatNo;
            }
        }
    }

    private void toNextStage(GameDO gameDO, HoldemGameBO gameBO, HoldemGameStageVO wssMsgVO) {
        // 开始翻转至下一阶段
        HoldemGameStage gameStage = HoldemGameStage.byCode(gameBO.getCurrentStage());
        HoldemGameStage nextStage = gameStage.nextStage();
        gameBO.setCurrentStage(nextStage.getCode());
        // 翻牌
        switch (nextStage) {
            case FLOP:
                gameBO.getCommunityCards().add(gameBO.getDeck().remove(0));
                gameBO.getCommunityCards().add(gameBO.getDeck().remove(0));
                gameBO.getCommunityCards().add(gameBO.getDeck().remove(0));
                break;
            case TURN:
                gameBO.getCommunityCards().add(gameBO.getDeck().remove(0));
                break;
            case RIVER:
                gameBO.getCommunityCards().add(gameBO.getDeck().remove(0));
                break;
        }

        HoldemWssStageMsgVO msgVO = new HoldemWssStageMsgVO();
        msgVO.setStage(nextStage.getCode());
        msgVO.setCommunityCards(gameBO.getCommunityCards());
        wssMsgVO.setStageAct(msgVO);
        gameDO.setBizValue(JSON.toJSONString(gameBO));
    }

    private boolean needToNextStage(Long gameId, HoldemGameBO gameBO, List<HoldemPlayerResVO> activePlayers) {

        if (HoldemGameStage.RIVER.equalByCode(gameBO.getCurrentStage())) {
            log.info("轮次翻转 -> 当前游戏已经到达河牌阶段，无需进行翻转, gameId={}", gameId);
            return false;
        }

        // 如果当前有人注额不一样，则不进行翻转
        for (HoldemPlayerResVO playerResVO : activePlayers) {
            if (playerResVO.getCurrentBet().compareTo(gameBO.getCurrentBetAmount()) != 0) {
                log.info("轮次翻转 -> 存在玩家注额不相同，不进行轮次翻转, gameId={}", gameId);
                return false;
            }
        }
        Integer nextStageStartSeatNo = this.getNextStageStartSeatNo(activePlayers, gameBO.getNextRoundStartSeatNo());
        if (!nextStageStartSeatNo.equals(gameBO.getCurSeatNo())) { //下注人为下轮开始点，则需要进行翻转
            log.info("轮次翻转 -> 玩家注额相同，但是还没有完成一圈,不进行翻转， gameId={}", gameId);
            return false;
        }
        if (activePlayers.size() == 1) { //仅剩余一个玩家
            HoldemPlayerResVO activePlayer = activePlayers.get(0);
            if (activePlayer.getCurrentBet().compareTo(gameBO.getCurrentBetAmount()) < 0) { //仅剩余的玩家注额没有达到最大，需要继续操作
                log.info("轮次翻转 -> 当前仅剩一个活跃玩家，且没有进行下注, gameId={}, playerId={}", gameId, activePlayer.getId());
                return false;
            }
        }
        return true;
    }

    private Integer getNextStageStartSeatNo(List<HoldemPlayerResVO> activePlayers, Integer nextRoundStartSeatNo) {
        List<Integer> activeSeatNos = activePlayers.stream().map(HoldemPlayerResVO::getSeatNo).collect(Collectors.toList());
        int nexStartSeatNo = nextRoundStartSeatNo;
        while (true) {
            nexStartSeatNo = nexStartSeatNo + 1;
            if (nexStartSeatNo > 8) {
                nexStartSeatNo = 1;
            }
            if (activeSeatNos.contains(nexStartSeatNo)) {
                return nexStartSeatNo;
            }
        }
    }

    private boolean needClose(GameDO gameDO, HoldemGameBO gameBO, List<HoldemPlayerResVO> activePlayers) {
        Long gameId = gameDO.getId();
        if (gameBO.getCurSeatNo().equals(-1)) { //-1 代表已经没有下一个玩家了，应该结束游戏
            log.info("轮次翻转 -> 当前没有下一个玩家，结束游戏, gameId={}", gameId);
            return true;
        }
        if (activePlayers.isEmpty()) {
            log.info("轮次翻转 -> 当前没有活跃玩家，结束游戏, gameId={}", gameId);
            return true;
        }
        if (activePlayers.size() == 1) { //仅剩余一个玩家
            HoldemPlayerResVO activePlayer = activePlayers.get(0);
            log.info("轮次翻转 -> 当前仅剩一个活跃玩家，判断注额, gameId={}, playerId={}", gameId, activePlayer.getId());
            if (activePlayer.getCurrentBet().compareTo(gameBO.getCurrentBetAmount()) >= 0) { //仅剩余的玩家注额没有达到最大，需要继续操作
                log.info("轮次翻转 -> 当前仅剩一个活跃玩家，且已经完成下注，结束游戏, gameId={}, playerId={}", gameId, activePlayer.getId());
                return true;
            }
        }
        return false;
    }

    private IncrStatus needIncr(HoldemGameBO gameBO, List<HoldemPlayerResVO> playerList) {
        if (!IncrStatus.INIT.equalByCode(gameBO.getIncrStatus())) {
            return IncrStatus.byCode(gameBO.getIncrStatus());
        }
        //未进行FOLD
        List<HoldemPlayerResVO> unFoldPlayers = playerList.stream()
                .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getFolded()))
                .collect(Collectors.toList());
        //所有的ALL-IN用户
        List<HoldemPlayerResVO> allinPlayers = unFoldPlayers.stream()
                .filter(playerRes -> BooleanUtils.toBoolean(playerRes.getHasAllIn()))
                .collect(Collectors.toList());
        // 仅剩下两人 && 两人都 ALL_IN
        boolean p1 = allinPlayers.size() == 2 && unFoldPlayers.size() == 2;
        // 公牌必须已经展示3张或者4张
        boolean p2 = gameBO.getCommunityCards().size() < 5 && gameBO.getCommunityCards().size() >= 3;

        if (p1 && p2) {
            return IncrStatus.BUYING;
        } else {
            return IncrStatus.NON;
        }
    }
}
