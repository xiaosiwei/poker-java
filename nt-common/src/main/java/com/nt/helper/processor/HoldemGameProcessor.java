package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.facade.DividendFacade;
import com.nt.helper.GameHelper;
import com.nt.helper.PlayerActionHelper;
import com.nt.model.bo.PlayerActionBO;
import com.nt.model.bo.game.holdem.HoldemCardBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemPlayerActionBO;
import com.nt.model.bo.game.holdem.HoldemPlayerBO;
import com.nt.model.res.Holdem.HoldemGameResVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemGameProcessor implements IGameProcessor {
    @Resource
    private GameRepository gameRepository;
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
    private DividendFacade dividendFacade;

    @Resource
    private RoomRepository roomRepository;

    public HoldemGameResVO buildGameRes(Long gameId) {
        GameDO gameDO = gameRepository.getById(gameId);
        HoldemGameResVO result = new HoldemGameResVO();
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        BeanUtils.copyProperties(gameBO, result);

        result.setRoomId(gameDO.getRoomId());
        result.setTableId(gameDO.getTableId());
        result.setStatus(gameDO.getStatus());

        return result;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public void startGame(TableDO tableDO, GameDO newGame, HoldemTableRuleResVO tableRuleResVO) {
        List<PlayerDO> playerDOS = playerRepository.listOnTableByTableId(tableDO.getId());
        HoldemGameResVO lastGame = buildGameRes(tableDO.getGameId());       // 上一场游戏信息
        HoldemGameBO gameBO = initGameBO(lastGame, playerDOS);
        newGame.setBizValue(JacksonUtils.toJsonString(gameBO));
        gameRepository.save(newGame);

        // 初始化玩家: 模拟玩家投注，前注、大小盲
        holdemPlayerProcessor.initGamePlayers(newGame, playerDOS, tableRuleResVO, gameBO);
    }

    /**
     * 关闭游戏、结算，并返回BO
     *
     * @param gameDO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Throwable.class)
    public void closeGame(GameDO gameDO) {
        if (gameRepository.updateStatus(gameDO.getId(), gameDO.getStatus(), GameStatus.DIVIDED.getCode())) {

            HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);

            List<PlayerActionBO<HoldemPlayerActionBO>> actionList = playerActionRepository.listBOByGameId(gameDO.getId(), HoldemPlayerActionBO.class);

            //ALL IN 数据
            List<PlayerActionBO<HoldemPlayerActionBO>> allinActionList = actionList.stream()
                    .filter(bo -> null != bo.getActionBO() && HoldemPlayerAction.ALL_IN.equalByCode(bo.getActionBO().getAction()))
                    .collect(Collectors.toList());
            //剔除ALL IN 数据
            if (CollectionUtils.isNotEmpty(allinActionList)) {
                actionList.removeAll(allinActionList);
            }
            //保险动作
            PlayerActionBO<HoldemPlayerActionBO> insurAction = actionList.stream()
                    .filter(bo -> null != bo.getActionBO() && HoldemPlayerAction.BUY_INSUR.equalByCode(bo.getActionBO().getAction()))
                    .findAny().orElse(null);
            Long insurPlayerId = null == insurAction ? null : insurAction.getPlayerId();
            if (null != insurPlayerId) {
                actionList.remove(insurAction);
            }
            // ALL IN之外，用户所有注额 (playerId -> amount)
            Map<Long, BigDecimal> chipAmountMap = this.calculate(actionList);
            // all in 情况下可能产生退款 (playerId -> amount), 将ALL IN实际的注额加入到chipAmountMap
            Map<Long, BigDecimal> backAmountMap = this.calculateAndReturnBackAmount(chipAmountMap, allinActionList, gameBO.getWinnerPlayerId());
            //计算应该分红的金额
            TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(gameDO.getTableId());
            Map<Long, BigDecimal> dividendMap  = this.calculateDividend(tableRuleDO, chipAmountMap);

            if (null != insurPlayerId) {
                //投保用户计算是否需要退,需要退则加入到backAmountMap
                this.calculate4Insur(chipAmountMap, backAmountMap, dividendMap, gameBO.getWinnerPlayerId(), insurPlayerId);
            }

            BigDecimal totalWin = BigDecimal.ZERO;
            for (BigDecimal value : chipAmountMap.values()) {
                totalWin = totalWin.add(value);
            }

            BigDecimal totalDividend = BigDecimal.ZERO;
            for (BigDecimal value : dividendMap.values()) {
                totalDividend = totalDividend.add(value);
            }

            BigDecimal realWin = totalWin.subtract(totalDividend);
            //1.胜利者增加金额
            playerRepository.addChipAmount(gameBO.getWinnerPlayerId(), realWin);
            //2.ALL IN 多余部分退回 & 买保险还输了的傻子也要退
            if (!backAmountMap.isEmpty()) {
                backAmountMap.forEach((playerId, amount) -> {
                    playerRepository.addChipAmount(playerId, amount);
                });
            }
            //分红
            List<PlayerDO> playerList = playerRepository.listByIds(dividendMap.keySet());
            // playerId -> userId
            Map<Long, Long> playerIdUserIdMap = CollectionUtils.isEmpty(playerList) ? new HashMap<>()
                    :playerList.stream().collect(Collectors.toMap(PlayerDO::getId, PlayerDO::getUserId));
            if (!dividendMap.isEmpty()) {

                RoomDO roomDO = roomRepository.getById(gameDO.getRoomId());

                BigDecimal dividendRate = tableRuleDO.getDividendRate();
                dividendMap.forEach((playerId, amount) -> {
                    Long userId = playerIdUserIdMap.get(playerId);
                    dividendFacade.dividend(WalletTypeEnum.byCode(roomDO.getWalletType()), userId, amount, dividendRate);
                });
            }
        }
    }

    private void calculate4Insur(Map<Long, BigDecimal> chipAmountMap, Map<Long, BigDecimal> backAmountMap,
                                 Map<Long, BigDecimal> dividendMap,
                                 Long winnerPlayerId, Long insurPlayerId) {
        if (!winnerPlayerId.equals(insurPlayerId)) { //倒霉的小伙子上保险了还输了。。。
            BigDecimal chipAmount = chipAmountMap.get(insurPlayerId);
            BigDecimal dividendAmount = dividendMap.get(insurPlayerId);
            dividendAmount = dividendAmount == null ? BigDecimal.ZERO : dividendAmount;
            BigDecimal backAmount = backAmountMap.get(insurPlayerId);
            backAmount = backAmount == null ? BigDecimal.ZERO : backAmount;
            // 退回金额 = 实际投注金额 + 多余ALL IN 金额 - 抽水
            backAmount = backAmount.add(chipAmount).subtract(dividendAmount);
            backAmountMap.put(insurPlayerId, backAmount);
            log.info("Game Close -> 计算保险失败金额，playerId={}, backAmount={}", insurPlayerId, backAmount);
        }
    }

    private Map<Long, BigDecimal> calculateDividend(TableRuleDO tableRuleDO, Map<Long, BigDecimal> chipAmountMap) {
        log.info("Game Close -> 计算分红，当前桌子规则配置：dividendRate={}, maxDividendAmount={}", tableRuleDO.getDividendRate(), tableRuleDO.getMaxDividendAmount());
        Map<Long, BigDecimal> dividendMap = new HashMap<>();
        chipAmountMap.forEach((buyerId, amount) -> {
            BigDecimal dividendAmount = amount.multiply(tableRuleDO.getDividendRate());
            dividendAmount = dividendAmount.compareTo(tableRuleDO.getMaxDividendAmount()) > 0 ? tableRuleDO.getMaxDividendAmount() : dividendAmount;
            dividendMap.put(buyerId, dividendAmount);
        });
        log.info("Game Close -> 计算分红，计算结果：dividendRate={}, maxDividendAmount={}， devidendRes={}",
                tableRuleDO.getDividendRate(), tableRuleDO.getMaxDividendAmount(), JSON.toJSONString(dividendMap));
        return dividendMap;
    }

    private Map<Long, BigDecimal> calculateAndReturnBackAmount(Map<Long, BigDecimal> chipAmountMap,
                                                               List<PlayerActionBO<HoldemPlayerActionBO>> allinActionList,
                                                               Long winnerPlayerId) {

        if (CollectionUtils.isEmpty(allinActionList)) {
            return new HashMap<>();
        }

        PlayerActionBO<HoldemPlayerActionBO> winnerAllInAction = allinActionList.stream()
                .filter(act -> act.getPlayerId().equals(winnerPlayerId)).findFirst().orElse(null);

        if (null == winnerAllInAction) {
            throw new RuntimeException("no winner in all in action list, game has bug !!!!");
        }

        BigDecimal max = winnerAllInAction.getOpChipAmount();

        Map<Long, BigDecimal> resMap = new HashMap<>();


        for (PlayerActionBO<HoldemPlayerActionBO> action : allinActionList) {

            if (!resMap.containsKey(action.getPlayerId())) {
                resMap.put(action.getPlayerId(), BigDecimal.ZERO);
            }

            BigDecimal chipAmount = action.getOpChipAmount();
            if (chipAmount.compareTo(max) > 0) {
                //需要退回的金额 = 实际ALL IN金额 - 赢家ALL IN金额
                resMap.put(action.getPlayerId(), chipAmount.subtract(max));
                chipAmount = max;
            }
            //增加注额
            chipAmountMap.put(action.getPlayerId(), resMap.get(action.getPlayerId()).add(chipAmount));
        }
        log.info("Game Close -> 包含ALL IN的投注计算结果为:{}", JSON.toJSONString(chipAmountMap));
        log.info("Game Close -> 包含ALL IN的退回计算结果为:{}", JSON.toJSONString(resMap));
        return resMap;
    }

    private Map<Long, BigDecimal> calculate(List<PlayerActionBO<HoldemPlayerActionBO>> actionList) {
        Map<Long, BigDecimal> resMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(actionList)) {
            for (PlayerActionBO<HoldemPlayerActionBO> action : actionList) {
                if (null == action.getOpChipAmount() || BigDecimal.ZERO.compareTo(action.getOpChipAmount()) == 0) {
                    continue;
                }
                if (resMap.containsKey(action.getPlayerId())) {
                    resMap.put(action.getPlayerId(), resMap.get(action.getPlayerId()).add(action.getOpChipAmount()));
                } else {
                    resMap.put(action.getPlayerId(), action.getOpChipAmount());
                }
            }
        }
        log.info("Game Close -> 不包含ALL IN的分红计算结果为:{}", JSON.toJSONString(resMap));
        return resMap;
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
        if (Objects.nonNull(lastGame)) {
            gameBO.setDealerPosition(nextAvailableSeatNo(existSeatNos, lastGame.getDealerPosition()));
        }
        gameBO.setSmallBlindPosition(nextAvailableSeatNo(existSeatNos, gameBO.getDealerPosition()));
        gameBO.setBigBlindPosition(nextAvailableSeatNo(existSeatNos, gameBO.getSmallBlindPosition()));
        gameBO.setGunPosition(nextAvailableSeatNo(existSeatNos, gameBO.getBigBlindPosition()));

        return gameBO;
    }

    private Integer nextAvailableSeatNo(List<Integer> seatNos, Integer curSeatNo) {
        Integer size = seatNos.size();
        AssertUtils.isTrue(size > 1, IResponseStatusMsg.APIEnum.GAME_START_ERROR);

        Integer result = curSeatNo;
        while (true) {
            result = (result + 1) % 8 + 1;
            if (seatNos.contains(result)) {
                return result;
            }
        }
    }

    private List<HoldemCardBO> initializeDeck() {
        List<HoldemCardBO> deck = new ArrayList<>();
        for (HoldemCardBO.Suit suit : HoldemCardBO.Suit.values()) {
            for (HoldemCardBO.Rank rank : HoldemCardBO.Rank.values()) {
                deck.add(new HoldemCardBO(rank, suit));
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
     *
     * @param gameId
     */
    @Transactional(rollbackFor = Throwable.class)
    public void advanceGameStage(Long gameId) {
        GameDO gameDO = gameRepository.getById(gameId);
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);

        List<HoldemPlayerResVO> playerResVOS = holdemPlayerProcessor.buildPlayerResList(gameDO.getTableId());

        // 计算未fold数，只有一个人就结束游戏，等待结算
        Integer unFoldCnt = 0;
        for (HoldemPlayerResVO playerResVO : playerResVOS) {
            if (!BooleanUtils.toBoolean(playerResVO.getFolded())) {
                unFoldCnt++;
            }
        }
        if (unFoldCnt <= 1) {
            gameHelper.closeGame(gameId);
            return;
        }

        // 如果当前有人注额不一样(且不为ALL IN)，则不翻转
        for (HoldemPlayerResVO playerResVO : playerResVOS) {
            if (!BooleanUtils.toBoolean(playerResVO.getFolded())) {
                if (playerResVO.getCurrentBet().compareTo(gameBO.getCurrentBetAmount()) != 0
                        && playerResVO.getChipAmount().compareTo(BigDecimal.ZERO) > 0) {
                    return;
                }
            }
        }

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
        gameDO.setBizValue(JacksonUtils.toJsonString(gameBO));
        gameRepository.updateById(gameDO);
    }
}
