package com.nt.helper.processor;

import com.google.common.collect.Lists;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.helper.GameHelper;
import com.nt.model.bo.game.holdem.HoldemCardBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.res.Holdem.HoldemGameResVO;
import com.nt.model.res.Holdem.HoldemPlayerResVO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class HoldemGameProcessor implements IGameProcessor {
    @Resource
    private GameRepository gameRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;
    @Resource
    private GameHelper gameHelper;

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
     * @param gameDO
     * @return
     */
    @Override
    public String closeGame(GameDO gameDO) {
        // TODO
        return "";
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
     * @param gameId
     */
    @Transactional(rollbackFor = Throwable.class)
    public void advanceGameStage(Long gameId) {
        GameDO gameDO = gameRepository.getById(gameId);
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);

        List<HoldemPlayerResVO>  playerResVOS = holdemPlayerProcessor.buildPlayerResList(gameDO.getTableId());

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
