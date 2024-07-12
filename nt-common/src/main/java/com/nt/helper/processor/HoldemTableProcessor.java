package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.components.game.handler.impl.action.HoldemIncrHandler;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.ActionHandlerBO;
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
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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

    @Override
    @Transactional(rollbackFor = Throwable.class)
    public void startGame(TableDO tableDO, HoldemPlayerReadyDTO readyDTO) {
        // 判断桌上有两人以上处理准备状态
        HoldemTableRuleResVO tableRuleResVO = tableRuleProcessor.buildTableRuleRes(tableDO);
        List<PlayerDO> playerList = playerRepository.listOnTableByTableId(tableDO.getId());

        Set<Long> readyPlayerIds = null == readyDTO ? null : readyDTO.getPlayerIds();

        if (CollectionUtils.isEmpty(playerList) || CollectionUtils.isEmpty(readyPlayerIds)) {
            log.warn("Game Start -> this tab has no users，table:{}, readyDTO={}", JSON.toJSONString(tableDO), JSON.toJSONString(readyDTO));
            return;
        }
        //就绪玩家列表
        List<PlayerDO> readyPlayerList = playerList.stream().filter(player -> readyPlayerIds.contains(player.getId()))
                .collect(Collectors.toList());
        if (readyPlayerList.size() < 2) {
            log.warn("Game Start -> this table user num less 2，table:{}", JSON.toJSONString(tableDO));
            return;
        }
        gameProcessor.startGame(tableDO, tableRuleResVO, readyPlayerList);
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

        if (null != gameDO && GameStatus.RUNNING.equalByCode(gameDO.getStatus())) {

            ActionHandlerBO handlerBO = gamingDataService.getByGameId(gameDO.getId());

            result.setGameResVO(gameProcessor.buildGameRes(handlerBO.getGameDO()));

            result.setPlayers(HoldemPlayerProcessor.buildHoldemPlayerResVO(handlerBO.getPlayerList(), handlerBO.getRelationList()));

            HoldemGameBO gameBO = JSON.parseObject(handlerBO.getGameDO().getBizValue(), HoldemGameBO.class);
            if (IncrStatus.BUYING.equalByCode(gameBO.getIncrStatus())) { //正在购买保险
                List<HoldemPlayerResVO> playerResVOS = HoldemPlayerProcessor.buildHoldemPlayerResVO(handlerBO.getPlayerList(), handlerBO.getRelationList());
                HoldemIncrActionVO incrActionVO = HoldemIncrHandler.buildHoldemIncrActionVO(gameBO, playerResVOS);
                result.setIncrAction(incrActionVO);
            } else {
                if (gameBO.getCurSeatNo() != -1 && CollectionUtils.isNotEmpty(gameBO.getCurActs())) {
                    HoldemNextActionVO nextActionVO = new HoldemNextActionVO();
                    nextActionVO.setSeatNo(gameBO.getCurSeatNo());
                    nextActionVO.setActs(gameBO.getCurActs());
                    nextActionVO.setPlayerId(handlerBO.getPlayerList().stream().filter(play ->
                            play.getSeatNo().equals(gameBO.getCurSeatNo())).findFirst().get().getId());
                    nextActionVO.setExpireMills(gameBO.getCurActExpireMills());
                    result.setCurAction(nextActionVO);
                }
            }
        }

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

        return result;
    }
}
