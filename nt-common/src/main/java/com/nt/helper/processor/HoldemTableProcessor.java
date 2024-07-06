package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.holdem.HoldemPlayerAction;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.components.game.handler.ActionHandlerFactory;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.ActionHandlerBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.model.req.beehive.TableSerialNoReqVO;
import com.nt.model.res.Holdem.*;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.service.GamingDataService;
import com.nt.utils.BeehiveUtils;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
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
    private HoldemPlayerReadyCache playerReadyCache;

    @Resource
    private ActionHandlerFactory actionHandlerFactory;

    @Override
    public void startGame(TableDO tableDO, HoldemPlayerReadyDTO readyDTO) {
        // 判断桌上有两人以上处理准备状态
        HoldemTableRuleResVO tableRuleResVO = tableRuleProcessor.buildTableRuleRes(tableDO);
        List<PlayerDO> playerList = playerRepository.listOnTableByTableId(tableDO.getId());

        Set<Long> readyPlayerIds = null == readyDTO ? null : readyDTO.getPlayerIds();

        if (CollectionUtils.isEmpty(playerList) || CollectionUtils.isEmpty(readyPlayerIds)) {
            log.warn("Game Start -> 当前桌子没有玩家，无法开局:{}, readyDTO={}", JSON.toJSONString(tableDO), JSON.toJSONString(readyDTO));
            return;
        }
        //就绪玩家列表
        List<PlayerDO> readyPlayerList = playerList.stream().filter(player -> readyPlayerIds.contains(player.getId()))
                .collect(Collectors.toList());
        if (readyPlayerList.size() < 2) {
            log.warn("Game Start -> 当前桌子玩家不足，无法开局:{}", JSON.toJSONString(tableDO));
            return;
        }
        GameDO gameDO = gameProcessor.startGame(tableDO, tableRuleResVO, readyPlayerList);

        ActionHandlerBO actionHandlerBO = gamingDataService.getByGameId(gameDO.getId());

        // 前注
        if (BigDecimal.ZERO.compareTo(tableRuleResVO.getAnte()) < 0) {
            for (PlayerDO playerDO : actionHandlerBO.getPlayerList()) {
                HoldemActionHandlerBO holdemActionHandlerBO = gamingDataService.getHoldemByGameId(gameDO.getId(), playerDO.getId());
                holdemActionHandlerBO.getRunningData().setPlayerAction(HoldemPlayerAction.ANTE);
                actionHandlerFactory.getHoldemActionHandler().doHandler(holdemActionHandlerBO);
            }
        }

        HoldemGameBO gameBO = JSON.parseObject(actionHandlerBO.getGameDO().getBizValue(), HoldemGameBO.class);

        for (PlayerDO playerDO : actionHandlerBO.getPlayerList()) {
            if (gameBO.getSmallBlindPosition().equals(playerDO.getSeatNo())) {
                HoldemActionHandlerBO holdemActionHandlerBO = gamingDataService.getHoldemByGameId(gameDO.getId(), playerDO.getId());
                holdemActionHandlerBO.getRunningData().setPlayerAction(HoldemPlayerAction.BET_SMALL_BLIND);
                actionHandlerFactory.getHoldemActionHandler().doHandler(holdemActionHandlerBO);
                break;
            }
        }

        for (PlayerDO playerDO : actionHandlerBO.getPlayerList()) {
            if (gameBO.getBigBlindPosition().equals(playerDO.getSeatNo())) {
                HoldemActionHandlerBO holdemActionHandlerBO = gamingDataService.getHoldemByGameId(gameDO.getId(), playerDO.getId());
                holdemActionHandlerBO.getRunningData().setPlayerAction(HoldemPlayerAction.BET_SMALL_BLIND);
                actionHandlerFactory.getHoldemActionHandler().doHandler(holdemActionHandlerBO);
                break;
            }
        }
        //删除就绪缓存
        playerReadyCache.remove(tableDO.getId().toString());
        //发送游戏开始消息
        HoldemWssMsgVO msgVO = new HoldemWssMsgVO();
        msgVO.setStartGame(true);
        wssFacade.send4HoldemByTableId(tableDO.getId(), msgVO);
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

        GameDO gameDO = gameRepository.getLastByTableId(tableDO.getId());

        if (GameStatus.RUNNING.equalByCode(gameDO.getStatus())) {

            ActionHandlerBO handlerBO = gamingDataService.getByGameId(gameDO.getId());

            result.setGameResVO(gameProcessor.buildGameRes(handlerBO.getGameDO()));

            List<PlayerDO> noGamingList = playerRepository.listByTableIdAndStatusList(tableId,
                    Arrays.asList(PlayerStatus.VIEW.getCode(), PlayerStatus.SIT_DOWN.getCode()));

            if (CollectionUtils.isNotEmpty(noGamingList)) {
                List<HoldemPlayerResVO> otherPlayers = HoldemPlayerProcessor.buildHoldemPlayerResVO(noGamingList);
                //观战玩家
                result.setViewPlayers(otherPlayers.stream().filter(
                        o -> PlayerStatus.VIEW.equalByCode(o.getStatus())).collect(Collectors.toList()));
                //添加坐下玩家
                result.getPlayers().addAll(otherPlayers.stream().filter(
                        o -> PlayerStatus.SIT_DOWN.equalByCode(o.getStatus())).collect(Collectors.toList()));
            }

            if (null != handlerBO.getNextAct()) {
                HoldemGameBO gameBO = JSON.parseObject(handlerBO.getGameDO().getBizValue(), HoldemGameBO.class);
                if (IncrStatus.BUYING.equalByCode(gameBO.getIncrStatus())) { //正在购买保险
                    result.setIncrAction((HoldemIncrActionVO) handlerBO.getNextAct());
                } else {
                    result.setCurAction((HoldemNextActionVO) handlerBO.getNextAct());
                }
            }

        }
        return result;
    }
}
