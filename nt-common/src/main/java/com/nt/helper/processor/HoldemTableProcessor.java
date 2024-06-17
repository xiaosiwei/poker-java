package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.model.req.beehive.TableSerialNoReqVO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.TableRuleRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import com.nt.utils.BeehiveUtils;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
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
    private HoldemPlayerProcessor playerProcessor;
    @Resource
    private WssFacade wssFacade;
    @Resource
    private GameRepository gameRepository;

    @Override
    public void notifyTableAll(TableDO tableDO) {
//        List<PlayerDO> playerDOList = playerRepository.listOnlineByTableId(tableDO.getId());
//        if (CollectionUtils.isEmpty(playerDOList)) {
//            return;
//        }
//        HoldemTableInfoResVO commonRes = buildTableRes(tableDO.getId());
//        // 观看玩家，需要屏蔽所有底牌
//        if (CollectionUtils.isNotEmpty(commonRes.getPlayers())) {
//            // 有人观看
//            if (CollectionUtils.isNotEmpty(commonRes.getViewPlayers())) {
//                HoldemTableInfoResVO viewRes = new HoldemTableInfoResVO();
//                BeanUtils.copyProperties(commonRes, viewRes);
//                // mask所有人的牌
//                viewRes.setPlayers(playerProcessor.maskPlayerCards(viewRes.getPlayers(), -1L));
//                SendMessageReqVO sendMessageReqVO = new SendMessageReqVO();
//                sendMessageReqVO.setMsgType(MsgTypeEnum.GAME_HOLDEM);
//                sendMessageReqVO.setBody(viewRes);
//                sendMessageReqVO.setToUserIds(viewRes.getViewPlayers().stream().map(
//                        HoldemPlayerResVO::getUserId).collect(Collectors.toList()));
//
//                BeehiveUtils.sendMsg(sendMessageReqVO);
//            }
//
//            // 桌上玩家
//            for (HoldemPlayerResVO tablePlayer : commonRes.getPlayers()) {
//                HoldemTableInfoResVO tableRes = new HoldemTableInfoResVO();
//                BeanUtils.copyProperties(commonRes, tableRes);
//                // mask非自己的牌
//                tableRes.setPlayers(playerProcessor.maskPlayerCards(tableRes.getPlayers(), tablePlayer.getUserId()));
//                SendMessageReqVO sendMessageReqVO = new SendMessageReqVO();
//                sendMessageReqVO.setMsgType(MsgTypeEnum.GAME_HOLDEM);
//                sendMessageReqVO.setBody(tableRes);
//                sendMessageReqVO.setToUserIds(Lists.newArrayList(tablePlayer.getUserId()));
//                BeehiveUtils.sendMsg(sendMessageReqVO); //发送wss消息
//            }
//        }
    }

    @Resource
    private TableRuleRepository tableRuleRepository;

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public void startGame(TableDO tableDO) {
        // 判断桌上有两人以上处理准备状态
        HoldemTableRuleResVO tableRuleResVO = tableRuleProcessor.buildTableRuleRes(tableDO);

        TableRuleDO tableRuleDO = tableRuleRepository.getTableRuleByTableId(tableDO.getId());
        HoldemTableRuleBO tableRuleBO = JacksonUtils.parseObject(tableRuleDO.getBizValue(), HoldemTableRuleBO.class);

        List<PlayerDO> playerList = playerRepository.listOnTableByTableId(tableDO.getId());
        if (playerList.size() < 2) {
            log.warn("Game Start -> 当前桌子玩家不足，无法开局:{}", JSON.toJSONString(tableDO));
            return;
        }

        List<PlayerDO> beggars = new ArrayList<>();
        BigDecimal minAmt = tableRuleBO.getAnte().add(tableRuleBO.getBigBlindAmount());
        for (PlayerDO player : playerList) {
            if (minAmt.compareTo(player.getChipAmount()) >= 0) { //余额不足
                player.setStatus(PlayerStatus.SIT_DOWN.getCode());
                beggars.add(player);
            }
        }

        if (CollectionUtils.isNotEmpty(beggars)) {
            //删除乞丐玩家
            playerList.removeAll(beggars);
            if (playerList.size() < 2) {
                log.warn("Game Start -> 当前桌子乞丐太多了，无法开局:{}", JSON.toJSONString(tableDO));
                return;
            }
            this.notifyBeggars(beggars);
        }

        HoldemWssMsgVO msgVO = gameProcessor.startGame(tableDO, tableRuleResVO, playerList);
        if (null != msgVO) {
            wssFacade.send4HoldemByTableId(tableDO.getId(), msgVO);
        }
    }

    private void notifyBeggars(List<PlayerDO> beggars) {
        List<PlayerDO> updateList = new ArrayList<>();
        beggars.forEach(playerDO -> {
            PlayerDO update = new PlayerDO();
            update.setId(playerDO.getId());
            update.setStatus(PlayerStatus.SIT_DOWN.getCode());
            updateList.add(update);
        });
        playerRepository.updateBatchById(updateList);
        beggars.forEach(playerDO -> {
            HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
            HoldemWssBuyInMsgVO buyInMsg = new HoldemWssBuyInMsgVO();
            buyInMsg.setAmt(playerDO.getChipAmount());
            buyInMsg.setPlayerId(playerDO.getId());
            buyInMsg.setSeatNo(playerDO.getSeatNo());
            msgVO.setBuyInAct(buyInMsg);
            wssFacade.send4Holdem(playerDO.getTableId(), playerDO.getUserId(), msgVO);
        });
    }

    public HoldemTableInfoResVO buildTableRes(Long tableId) {
        HoldemTableInfoResVO result = new HoldemTableInfoResVO();
        TableDO tableDO = tableRepository.getById(tableId);
        BeanUtils.copyProperties(tableDO, result);
        //设置消息序列号
        result.setMsgSerialNo(BeehiveUtils.getTableSerialNo(TableSerialNoReqVO.builder().tableId(tableId).build()));

        HoldemTableBO tableBO = JacksonUtils.parseObject(tableDO.getBizValue(), HoldemTableBO.class);
        result.setDealerPosition(tableBO.getDealerPosition());
        result.setSmallBlindPosition(tableBO.getSmallBlindPosition());
        result.setBigBlindPosition(tableBO.getBigBlindPosition());

        result.setTableRuleResVO(tableRuleProcessor.buildTableRuleRes(tableDO));

        GameDO gameDO = gameRepository.getById(tableDO.getGameId());
        result.setGameResVO(gameProcessor.buildGameRes(gameDO));

        HoldemGameBO gameBO = JSON.parseObject(gameDO.getBizValue(), HoldemGameBO.class);


        List<HoldemPlayerResVO> allPlayerResList = playerProcessor.listPlayerResByGameId(gameDO.getId());
        //活跃用户为：未进行FOLD & 未ALL-IN
        List<HoldemPlayerResVO> activePlayers = allPlayerResList.stream()
                .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getFolded()))
                .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getHasAllIn()))
                .collect(Collectors.toList());

        HoldemNextActionVO curActionVO = gameProcessor.buildHoldemNextActionVO(gameBO, activePlayers, gameBO.getCurSeatNo());
        result.setCurAction(curActionVO);
//        result.setPlayerActionResVOS(playerActionProcessor.buildPlayerActionRes(tableDO.getGameId()));
        if (CollectionUtils.isNotEmpty(allPlayerResList)) {
            result.setViewPlayers(allPlayerResList.stream().filter(
                    o -> PlayerStatus.VIEW.equalByCode(o.getStatus())).collect(Collectors.toList()));
            result.setPlayers(allPlayerResList.stream().filter(
                            o -> PlayerStatus.SIT_DOWN.equalByCode(o.getStatus()) || PlayerStatus.ONLINE.equalByCode(o.getStatus()))
                    .collect(Collectors.toList()));
        }
        return result;
    }
}
