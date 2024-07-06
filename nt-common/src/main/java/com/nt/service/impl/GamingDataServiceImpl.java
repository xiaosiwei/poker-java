package com.nt.service.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.GamingDataCache;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.model.bo.game.ActionHandlerBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerRelationBO;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.service.GamingDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author tutu
 * @Date 2024/7/6
 **/
@Service
@Slf4j
public class GamingDataServiceImpl implements GamingDataService {

    @Resource
    private GamingDataCache gamingDataCache;

    @Resource
    private GameRepository gameRepository;

    @Resource
    private TableRepository tableRepository;

    @Resource
    private TableRuleRepository tableRuleRepository;

    @Resource
    private PlayerRepository playerRepository;

    @Resource
    private GamePlayerRelationRepository gamePlayerRelationRepository;

    @Resource
    private PlayerActionRepository playerActionRepository;

    @Override
    public HoldemActionHandlerBO getHoldemByGameId(Long gameId, Long playerId) {
        HoldemActionHandlerBO handlerBO = gamingDataCache.getHoldemActionHandlerBO(gameId, playerId);
        if (null == handlerBO) {
            this.initCache(gameId);
        }
        return gamingDataCache.getHoldemActionHandlerBO(gameId, playerId);
    }

    @Override
    public ActionHandlerBO getByGameId(Long gameId) {
        return gamingDataCache.get(gameId.toString());
    }

    @Override
    public void initCache(Long gameId) {
        GameDO gameDO = gameRepository.getById(gameId);
        if (null == gameDO) {
            return;
        }
        TableDO tableDO = tableRepository.getById(gameDO.getTableId());
        TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
        List<PlayerDO> playerList = playerRepository.listByTableIdAndStatus(tableDO.getId(), PlayerStatus.ONLINE.getCode());
        List<GamePlayerRelationDO> relationDOList = gamePlayerRelationRepository.listByGameId(gameId);
        List<PlayerActionDO> actionDOList = playerActionRepository.listByGameId(gameId);
        ActionHandlerBO actionHandlerBO = this.buildCacheData(tableDO, tableRuleDO, gameDO, relationDOList, playerList, actionDOList);
        gamingDataCache.put(gameDO.getId().toString(), actionHandlerBO);
    }

    @Override
    public void refreshCache(ActionHandlerBO handlerBO) {
        gamingDataCache.put(handlerBO.getGameDO().getId().toString(), handlerBO);
    }

    @Override
    public void refreshCache(HoldemActionHandlerBO handlerBO) {
        long begin = System.currentTimeMillis();
        handlerBO.getTableDO().setBizValue(JSON.toJSONString(handlerBO.getTableBO()));
        handlerBO.getGameDO().setBizValue(JSON.toJSONString(handlerBO.getGameBO()));
        handlerBO.getRelationBO().setBizValue(JSON.toJSONString(handlerBO.getPlayerBO()));
        ActionHandlerBO resultBO = new ActionHandlerBO();
        BeanUtils.copyProperties(handlerBO, resultBO);
        log.info("写入游戏缓存，数据组装，耗时:{}", System.currentTimeMillis() - begin);
        this.refreshCache(resultBO);
        log.info("写入游戏缓存，数据组装&&写入缓存，耗时:{}", System.currentTimeMillis() - begin);
    }

    private ActionHandlerBO buildCacheData(TableDO tableDO, TableRuleDO tableRuleDO, GameDO gameDO,
                                           List<GamePlayerRelationDO> relationDOList,
                                           List<PlayerDO> playerList, List<PlayerActionDO> actionDOList) {
        ActionHandlerBO handlerBO = new ActionHandlerBO();
        handlerBO.setTableDO(tableDO);
        handlerBO.setTableRuleDO(tableRuleDO);
        handlerBO.setGameDO(gameDO);
        handlerBO.setRelationList(relationDOList.stream().map(rela -> {
            HoldemGamePlayerRelationBO relationBO = new HoldemGamePlayerRelationBO();
            BeanUtils.copyProperties(rela, relationBO);
            relationBO.setPlayerBO(JSON.parseObject(rela.getBizValue(), HoldemGamePlayerBO.class));
            return relationBO;
        }).collect(Collectors.toList()));
        handlerBO.setPlayerList(playerList);
        handlerBO.setActionList(actionDOList);
        return handlerBO;
    }
}
