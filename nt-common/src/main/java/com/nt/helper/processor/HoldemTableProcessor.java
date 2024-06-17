package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nt.common.enums.beehive.MsgTypeEnum;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.req.beehive.SendMessageReqVO;
import com.nt.model.req.beehive.TableSerialNoReqVO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.utils.BeehiveUtils;
import com.nt.utils.JacksonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Component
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

    @Override
    public void startGame(TableDO tableDO, GameDO newGame) {
        // 判断桌上有两人以上处理准备状态
        List<PlayerDO> playerDOList = playerRepository.listOnTableByTableId(tableDO.getId());
        HoldemTableRuleResVO tableRuleResVO = tableRuleProcessor.buildTableRuleRes(tableDO);
        // TODO: 确认玩家剩下chip与最小注，如果不够则主动通知:并且恢复为观战模式，推一条带入提示消息
        if (CollectionUtils.size(playerDOList) < 2) {
            return;
        }
        HoldemWssMsgVO msgVO = gameProcessor.startGame(tableDO, newGame, tableRuleResVO);
        if (null != msgVO) {
            wssFacade.send4HoldemByTableId(tableDO.getId(), msgVO);
        }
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
