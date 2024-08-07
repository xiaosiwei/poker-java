package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.HoldemGameStage;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.components.game.handler.impl.pre.HoldemPreActionHandler;
import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.res.Holdem.HoldemGameResVO;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.repository.game.GamePlayerRelationRepository;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.service.GamingDataService;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
    private GamePlayerRelationRepository gamePlayerRelationRepository;

    @Resource
    private GamingDataService gamingDataService;

    @Resource
    private HoldemPreActionHandler holdemPreActionHandler;


    private HoldemGameResVO getLastGameResVO(Long tableId) {
        GameDO gameDO = gameRepository.getLastByTableId(tableId);
        return null == gameDO ? null : buildGameRes(gameDO);
    }

    public HoldemGameResVO buildGameRes(GameDO gameDO) {
        HoldemGameResVO result = new HoldemGameResVO();
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        BeanUtils.copyProperties(gameBO, result);
        result.setId(gameDO.getId());
        result.setStatus(gameDO.getStatus());
        return result;
    }

    public HoldemGameResVO buildGameRes(HoldemActionHandlerBO handlerBO) {
        HoldemGameResVO result = new HoldemGameResVO();
        HoldemGameBO gameBO = handlerBO.getGameBO();
        BeanUtils.copyProperties(gameBO, result);
        result.setId(handlerBO.getGameDO().getId());
        result.setStatus(handlerBO.getGameDO().getStatus());
        result.setPools(gameBO.getRewardPoolList());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public void startGame(TableDO tableDO, HoldemTableRuleResVO tableRuleResVO, List<PlayerDO> playerList) {
        HoldemGameResVO lastGame = getLastGameResVO(tableDO.getId());// 上一场游戏信息
        HoldemGameBO gameBO = initGameBO(lastGame, playerList, tableRuleResVO);
        //更新桌子状态
        TableDO update = new TableDO();
        update.setId(tableDO.getId());
        update.setStatus(TableStatus.RUNNING.getCode());
        update.setGameRound(tableDO.getGameRound() + 1);
        tableRepository.updateById(update);
        //创建游戏
        GameDO newGame = new GameDO();
        newGame.setAdminUserId(tableDO.getAdminUserId());
        newGame.setTableId(tableDO.getId());
        newGame.setWalletType(tableDO.getWalletType());
        newGame.setStatus(GameStatus.RUNNING.getCode());
        newGame.setBizValue(JacksonUtils.toJsonString(gameBO));
        //更新玩家都为游戏中
        //所有玩家状态更新为游戏中
        playerRepository.updateStatus(playerList.stream().map(PlayerDO::getId).collect(Collectors.toList()), PlayerStatus.ONLINE.getCode());
        //创建游戏-玩家关系(这里会弹出gameBO的牌)
        List<GamePlayerRelationDO> relationList = playerList.stream()
                .map(player -> new GamePlayerRelationDO(tableDO, player, gameBO))
                .collect(Collectors.toList());
        newGame.setBizValue(JSON.toJSONString(gameBO));
        gameRepository.save(newGame);

        for (GamePlayerRelationDO relationDO : relationList) {
            relationDO.setGameId(newGame.getId());
            relationDO.setGameStatus(newGame.getStatus());
        }
        //更新玩家-游戏关系
        gamePlayerRelationRepository.saveBatch(relationList);
        //前注、小盲，大盲
        HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(newGame.getId(), null);
        log.info("start game -> newGameId={}, dataGameId={}", newGame.getId(), handlerBO.getGameDO().getId());
        // 前注
        if (null != tableRuleResVO.getAnte() && BigDecimal.ZERO.compareTo(tableRuleResVO.getAnte()) < 0) {
            for (PlayerDO playerDO : handlerBO.getPlayerList()) {
                //初始化当前会员数据
                handlerBO.initCurPlayData(playerDO.getId());
                handlerBO.getRunningData().setPlayerAction(HoldemPlayerAction.ANTE);
                holdemPreActionHandler.doHandler(handlerBO);
            }
            handlerBO.calculateRewardPool();
        }
        // 小盲
        for (PlayerDO playerDO : handlerBO.getPlayerList()) {
            if (gameBO.getSmallBlindPosition().equals(playerDO.getSeatNo())) {
                //初始化当前会员数据
                handlerBO.initCurPlayData(playerDO.getId());
                handlerBO.getRunningData().setPlayerAction(HoldemPlayerAction.BET_SMALL_BLIND);
                holdemPreActionHandler.doHandler(handlerBO);
                break;
            }
        }
        // 大盲
        for (PlayerDO playerDO : handlerBO.getPlayerList()) {
            if (gameBO.getBigBlindPosition().equals(playerDO.getSeatNo())) {
                //初始化当前会员数据
                handlerBO.initCurPlayData(playerDO.getId());
                handlerBO.getRunningData().setPlayerAction(HoldemPlayerAction.BET_BIG_BLIND);
                holdemPreActionHandler.doHandler(handlerBO);
                break;
            }
        }

        // 枪口
        if (null != tableRuleResVO.getGunAmount() && tableRuleResVO.getGunAmount().compareTo(BigDecimal.ZERO) > 0) {
            for (PlayerDO playerDO : handlerBO.getPlayerList()) {
                if (gameBO.getGunPosition().equals(playerDO.getSeatNo())) {
                    //初始化当前会员数据
                    handlerBO.initCurPlayData(playerDO.getId());
                    handlerBO.getRunningData().setPlayerAction(HoldemPlayerAction.GUN);
                    holdemPreActionHandler.doHandler(handlerBO);
                    break;
                }
            }
        }

    }

    /**
     * 初始化庄家、小盲、大盲、枪口位置
     */
    private HoldemGameBO initGameBO(HoldemGameResVO lastGame, List<PlayerDO> tablePlayers, HoldemTableRuleResVO tableRuleResVO) {
        HoldemGameBO gameBO = new HoldemGameBO();
        gameBO.setDeck(initializeDeck());
        gameBO.setOriginDeck(gameBO.getDeck());
        gameBO.setCommunityCards(Lists.newArrayList());
        gameBO.setPot(BigDecimal.ZERO);
        gameBO.setCurrentStage(HoldemGameStage.PREFLOP.getCode());
        gameBO.setIncrStatus(IncrStatus.INIT.getCode());
        List<Integer> existSeatNos = tablePlayers.stream().map(PlayerDO::getSeatNo).collect(Collectors.toList());
        gameBO.setDealerPosition(nextAvailableSeatNo(existSeatNos, 0));
        if (null != lastGame) {
            gameBO.setDealerPosition(nextAvailableSeatNo(existSeatNos, lastGame.getDealerPosition()));
        }
        // 如果上一场游戏不为空，则重新调整庄家位置
        gameBO.setSmallBlindPosition(nextAvailableSeatNo(existSeatNos, gameBO.getDealerPosition()));
        gameBO.setBigBlindPosition(nextAvailableSeatNo(existSeatNos, gameBO.getSmallBlindPosition()));
        gameBO.setGunPosition(nextAvailableSeatNo(existSeatNos, gameBO.getBigBlindPosition()));

        //有枪口必下则枪口下一位为首位,否则下一行动位为枪口位
        if (null != tableRuleResVO.getGunAmount() && BigDecimal.ZERO.compareTo(tableRuleResVO.getGunAmount()) < 0) {
            gameBO.setCurSeatNo(nextAvailableSeatNo(existSeatNos, gameBO.getGunPosition()));
            gameBO.setNextRoundStartSeatNo(gameBO.getGunPosition()); //默认下轮开始位置为枪口位
        } else {
            gameBO.setCurSeatNo(gameBO.getGunPosition());
            gameBO.setNextRoundStartSeatNo(gameBO.getBigBlindPosition()); //默认下轮开始位置为大盲位
        }
        return gameBO;
    }

    private Integer nextAvailableSeatNo(List<Integer> seatNos, Integer curSeatNo) {
        int size = seatNos.size();
        AssertUtils.isTrue(size > 1, IResponseStatusMsg.APIEnum.GAME_START_ERROR);
        int result = curSeatNo;
        for (int i = 0; i < 8; i++) {
            int des = (result + i) % 8 + 1;
            if (seatNos.contains(des)) {
                return des;
            }
        }
        return -1;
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

}
