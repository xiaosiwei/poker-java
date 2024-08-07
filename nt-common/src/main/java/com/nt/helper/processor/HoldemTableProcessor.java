package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.cache.GameActionExpireCache;
import com.nt.common.cache.PlayerStandUpExpireCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.components.game.handler.impl.action.HoldemActionHandler;
import com.nt.components.game.handler.impl.action.HoldemIncrHandler;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.Card;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.service.GamingDataService;
import com.nt.utils.HandEvaluator;
import com.nt.utils.PokerHand;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class HoldemTableProcessor implements ITableProcessor {
    @Resource
    private TableRepository tableRepository;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private HoldemTableRuleProcessor tableRuleProcessor;
    @Resource
    private HoldemGameProcessor gameProcessor;

    @Resource
    private GamingDataService gamingDataService;
    @Resource
    private WssFacade wssFacade;
    @Resource
    private GameRepository gameRepository;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Resource
    private RedisLock redisLock;

    @Resource
    private PlayerStandUpExpireCache playerStandUpExpireCache;

    @Resource
    private GameActionExpireCache gameActionExpireCache;

    @Override
    public void startGame(TableDO tableDO) {
        // 判断桌上有两人以上处理准备状态
        HoldemTableRuleResVO tableRuleResVO = tableRuleProcessor.buildTableRuleRes(tableDO);
        try (AutoReleaseLock lock = redisLock.tryLockAndWait(RedisLockTypeEnum.TABLE_ID, tableDO.getId())) {
            if (!lock.getSuccess()) {
                log.warn("user stand up，lock fail, tableId={}", tableDO.getId());
                throw new APIRuntimeException(IResponseStatusMsg.APIEnum.LOCK_FAIL);
            }
            boolean success = Boolean.TRUE.equals(transactionTemplate.execute(transactionStatus -> {
                List<PlayerDO> playerList = playerRepository.listByTableIdAndStatusList(tableDO.getId(), Arrays.asList(PlayerStatus.SIT_DOWN.getCode(), PlayerStatus.ONLINE.getCode()));
                if (CollectionUtils.isNotEmpty(playerList) && playerList.size() >= 2) {
                    gameProcessor.startGame(tableDO, tableRuleResVO, playerList);
                    return true;
                }
                return false;
            }));

            if (success) {
                //发送游戏开始消息
                HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
                msgVO.setStartGame(true);
                wssFacade.send4HoldemByTableId(tableDO.getId(), msgVO);
            }
        } catch (Throwable t) {
            log.error("auto start game, exception", t);
        }
    }


    public HoldemTableInfoResVO buildTableRes(Long tableId) {
        HoldemTableInfoResVO result = new HoldemTableInfoResVO();

        TableDO tableDO = tableRepository.getById(tableId);
        BeanUtils.copyProperties(tableDO, result);
        //设置消息序列号
        result.setMsgSerialNo(wssFacade.getSerialNo(tableId));
//        HoldemTableBO tableBO = JacksonUtils.parseObject(tableDO.getBizValue(), HoldemTableBO.class);
//        result.setDealerPosition(ruleResVO.get());
//        result.setSmallBlindPosition(tableBO.getSmallBlindPosition());
//        result.setBigBlindPosition(tableBO.getBigBlindPosition());

        result.setTableRuleResVO(tableRuleProcessor.buildTableRuleRes(tableDO));

        GameDO gameDO = gameRepository.getLastByTableId(tableDO.getId());

        if (null != gameDO && GameStatus.RUNNING.equalByCode(gameDO.getStatus())) {

            HoldemActionHandlerBO handlerBO = gamingDataService.getHoldemByGameId(gameDO.getId(), null);

            result.setGameResVO(gameProcessor.buildGameRes(handlerBO));

            List<HoldemPlayerResVO> resVOList = HoldemPlayerProcessor.buildHoldemPlayerResVO(handlerBO.getPlayerList(),
                    handlerBO.getRelationList(), handlerBO.getGameBO().getCommunityCards());

            result.setPlayers(resVOList);
            HoldemGameBO gameBO = JSON.parseObject(handlerBO.getGameDO().getBizValue(), HoldemGameBO.class);
            if (IncrStatus.BUYING.equalByCode(gameBO.getIncrStatus())) { //正在购买保险
                HoldemIncrActionVO incrActionVO = HoldemIncrHandler.buildHoldemIncrActionVO(handlerBO);
                if (null != incrActionVO) {
                    Long expireMills = gameActionExpireCache.get(gameDO.getId().toString());
                    incrActionVO.setExpireMills(expireMills == null ? System.currentTimeMillis() : expireMills);
                    result.setIncrAction(incrActionVO);
                }
            } else {
                if (gameBO.getCurSeatNo() != -1 && CollectionUtils.isNotEmpty(gameBO.getCurActs())) {
                    HoldemNextActionVO nextActionVO = HoldemActionHandler.buildHoldemNextActionVO(handlerBO, handlerBO.getGameBO().getCurSeatNo());
                    Long expireMills = gameActionExpireCache.get(gameDO.getId().toString());
                    nextActionVO.setExpireMills(expireMills == null ? System.currentTimeMillis() : expireMills);
                    result.setCurAction(nextActionVO);
                }
            }
        }

        List<PlayerDO> noGamingList = playerRepository.listByTableIdAndStatusList(tableId,
                Arrays.asList(PlayerStatus.VIEW.getCode(), PlayerStatus.SIT_DOWN.getCode(), PlayerStatus.STAND_UP.getCode()));
        if (CollectionUtils.isNotEmpty(noGamingList)) {
            List<HoldemPlayerResVO> otherPlayers = this.buildHoldemPlayerResVO(noGamingList);
            //观战玩家
            result.setViewPlayers(otherPlayers.stream().filter(
                    o -> PlayerStatus.VIEW.equalByCode(o.getStatus())).collect(Collectors.toList()));
            //添加坐下玩家
            result.getPlayers().addAll(otherPlayers.stream().filter(
                            o -> PlayerStatus.SIT_DOWN.equalByCode(o.getStatus())
                                    || PlayerStatus.STAND_UP.equalByCode(o.getStatus()))
                    .collect(Collectors.toList()));
        }

        return result;
    }

    public List<HoldemPlayerResVO> buildHoldemPlayerResVO(List<PlayerDO> playerDOS) {
        List<HoldemPlayerResVO> result = Lists.newArrayList();
        for (PlayerDO playerDO : playerDOS) {
            HoldemPlayerResVO resVO = new HoldemPlayerResVO(playerDO, null);
            //设置站起超时时间
            if (PlayerStatus.STAND_UP.equalByCode(playerDO.getStatus())) {
                resVO.setStandUpExpireMills(playerStandUpExpireCache.get(playerDO.getUserId()));
            }
            result.add(resVO);
        }
        return result;
    }

    public static void main(String[] args) {
        HandEvaluator evaluator = new HandEvaluator();

        List<Card> cards = new ArrayList<>();
        cards.add(new Card(Card.Rank.ACE, Card.Suit.CLUBS));
        cards.add(new Card(Card.Rank.KING, Card.Suit.DIAMONDS));

//        List<Card> cards1 = new ArrayList<>();
//        cards.add(new Card(Card.Rank.KING, Card.Suit.CLUBS));
//        cards.add(new Card(Card.Rank.KING, Card.Suit.DIAMONDS));
//        cards.add(new Card(Card.Rank.KING, Card.Suit.HEARTS));

        PokerHand hand = evaluator.evaluateHand(cards);

        System.out.println(hand.getRank());
    }

}
