package com.nt.service.impl;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.GamingDataCache;
import com.nt.common.enums.RedisLockTypeEnum;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.lock.AutoReleaseLock;
import com.nt.common.lock.RedisLock;
import com.nt.model.bo.game.ActionHandlerBO;
import com.nt.model.bo.game.HoldemActionHandlerBO;
import com.nt.model.bo.game.HoldemActionRuntimeBO;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemGamePlayerBO;
import com.nt.model.bo.game.holdem.HoldemTableBO;
import com.nt.model.bo.game.holdem.HoldemTableRuleBO;
import com.nt.repository.game.*;
import com.nt.repository.game.domain.*;
import com.nt.service.GamingDataService;
import com.nt.utils.HexUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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

    @Resource
    private RedisLock redisLock;

    @Value("${gaming.cache.switch:true}")
    private Boolean useCache;

    @Override
    public HoldemActionHandlerBO getHoldemByGameId(Long gameId, Long playerId) {
        long begin = System.currentTimeMillis();
        ActionHandlerBO handlerBO = this.getByGameId(gameId);
        HoldemActionHandlerBO resultBO = null == handlerBO ? null : toHoldem(handlerBO, playerId);
        log.info("[game base data] -> cost:{}", System.currentTimeMillis() - begin);
        return resultBO;
    }

    @Override
    public ActionHandlerBO getByGameId(Long gameId) {
        return useCache ? getFromCache(gameId) : getFromDB(gameId);
    }

    @Override
    public ActionHandlerBO getFromDB(Long gameId) {
        GameDO gameDO = gameRepository.getById(gameId);
        if (null == gameDO) {
            return null;
        }
        gameDO.setDataMd5(HexUtils.md5Hex(gameDO.toSimpleString()));

        TableDO tableDO = tableRepository.getById(gameDO.getTableId());
        tableDO.setDataMd5(HexUtils.md5Hex(tableDO.toSimpleString()));

        TableRuleDO tableRuleDO = tableRuleRepository.getById(tableDO.getTableRuleId());
        List<PlayerDO> playerList = playerRepository.listByTableIdAndStatus(tableDO.getId(), PlayerStatus.ONLINE.getCode());
        for (PlayerDO playerDO : playerList) {
            playerDO.setDataMd5(HexUtils.md5Hex(playerDO.toSimpleString()));
        }

        List<GamePlayerRelationDO> relationDOList = gamePlayerRelationRepository.listByGameId(gameId);
        for (GamePlayerRelationDO relationDO : relationDOList) {
            relationDO.setDataMd5(HexUtils.md5Hex(relationDO.toSimpleString()));
        }
//        List<PlayerActionDO> actionDOList = playerActionRepository.listByGameId(gameId);
        List<PlayerActionDO> actionDOList = new ArrayList<>();
        return this.buildCacheData(tableDO, tableRuleDO, gameDO, relationDOList, playerList, actionDOList);
    }

    @Override
    public Boolean isUseCache() {
        return useCache;
    }

    @Override
    public void refresh(ActionHandlerBO handlerBO) {
        this.refresh(handlerBO, false);
    }

    @Override
    public void refresh(HoldemActionHandlerBO handlerBO) {
        this.refresh(handlerBO, false);
    }

    @Override
    public void refresh(ActionHandlerBO handlerBO, Boolean dbRefresh) {
        if (useCache) {
            if (dbRefresh) {
                this.refreshToDB(handlerBO);
            }
            gamingDataCache.put(handlerBO.getGameDO().getId().toString(), handlerBO);
        } else {
            this.refreshToDB(handlerBO);
        }
    }

    @Override
    public void refresh(HoldemActionHandlerBO handlerBO, Boolean dbRefresh) {
        long begin = System.currentTimeMillis();
//        handlerBO.getTableDO().setBizValue(JSON.toJSONString(handlerBO.getTableBO()));
        handlerBO.getGameDO().setBizValue(JSON.toJSONString(handlerBO.getGameBO()));
        handlerBO.getRelationDO().setBizValue(JSON.toJSONString(handlerBO.getPlayerBO()));
        ActionHandlerBO resultBO = new ActionHandlerBO();
        BeanUtils.copyProperties(handlerBO, resultBO);
        this.refresh(resultBO, dbRefresh);
        log.info("[save game base data] -> cost:{}", System.currentTimeMillis() - begin);
    }

    private ActionHandlerBO buildCacheData(TableDO tableDO, TableRuleDO tableRuleDO, GameDO gameDO,
                                           List<GamePlayerRelationDO> relationDOList,
                                           List<PlayerDO> playerList, List<PlayerActionDO> actionDOList) {
        ActionHandlerBO handlerBO = new ActionHandlerBO();
        handlerBO.setTableDO(tableDO);
        handlerBO.setTableRuleDO(tableRuleDO);
        handlerBO.setGameDO(gameDO);
        handlerBO.setRelationList(relationDOList);
        handlerBO.setPlayerList(playerList);
        handlerBO.setActionList(actionDOList);
        return handlerBO;
    }

    /**
     * @param handlerBO 内存数据
     */
    private void refreshToDB(ActionHandlerBO handlerBO) {
        //更新游戏
        if (handlerBO.getGameDO().hasChanged()) {
            gameRepository.updateById(handlerBO.getGameDO());
            handlerBO.getGameDO().setDataMd5(HexUtils.md5Hex(handlerBO.getGameDO().toSimpleString()));
        }
        //更新table
        if (handlerBO.getTableDO().hasChanged()) {
            tableRepository.updateById(handlerBO.getTableDO());
            handlerBO.getTableDO().setDataMd5(HexUtils.md5Hex(handlerBO.getTableDO().toSimpleString()));
        }
        //更新会员
        List<PlayerDO> updateList = handlerBO.getPlayerList().stream()
                .filter(PlayerDO::hasChanged).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateList)) {
            playerRepository.updateBatchById(updateList);
            for (PlayerDO playerDO : updateList) {
                playerDO.setDataMd5(HexUtils.md5Hex(playerDO.toSimpleString()));
            }
        }
        //更新relation
        List<GamePlayerRelationDO> updateRelationList = handlerBO.getRelationList().stream()
                .filter(GamePlayerRelationDO::hasChanged).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateRelationList)) {
            gamePlayerRelationRepository.updateBatchById(updateRelationList);
            for (GamePlayerRelationDO relationDO : updateRelationList) {
                relationDO.setDataMd5(HexUtils.md5Hex(relationDO.toSimpleString()));
            }
        }
        //创建动作
        if (CollectionUtils.isNotEmpty(handlerBO.getActionList())) {
            playerActionRepository.saveBatch(handlerBO.getActionList());
            handlerBO.getActionList().clear();
        }
    }

    private ActionHandlerBO getFromCache(Long gameId) {
        ActionHandlerBO handlerBO = gamingDataCache.get(gameId.toString());
        if (null == handlerBO) {
            try (AutoReleaseLock releaseLock = redisLock.tryLockAndWait(RedisLockTypeEnum.GAME_CACHE, gameId)) {
                if (releaseLock.getSuccess()) {
                    handlerBO = gamingDataCache.get(gameId.toString());
                    if (null == handlerBO) {
                        handlerBO = this.getFromDB(gameId);
                        if (null != handlerBO) {
                            gamingDataCache.put(gameId.toString(), handlerBO);
                        }
                        return handlerBO;
                    } else {
                        return null;
                    }
                }
            } catch (Throwable t) {
                log.error("lock fail", t);
            }
            handlerBO = gamingDataCache.get(gameId.toString());
        }
        return handlerBO;
    }

    private HoldemActionHandlerBO toHoldem(ActionHandlerBO handlerBO, Long playerId) {
        HoldemActionHandlerBO resultBO = new HoldemActionHandlerBO();
        BeanUtils.copyProperties(handlerBO, resultBO);
//        resultBO.setTableBO(JSON.parseObject(resultBO.getTableDO().getBizValue(), HoldemTableBO.class));
        resultBO.setTableRuleBO(JSON.parseObject(resultBO.getTableRuleDO().getBizValue(), HoldemTableRuleBO.class));
        resultBO.setGameBO(JSON.parseObject(resultBO.getGameDO().getBizValue(), HoldemGameBO.class));
        if (null != playerId) {
            resultBO.setPlayerDO(resultBO.getPlayerList().stream().filter(play -> play.getId().equals(playerId)).findFirst().orElse(null));
            resultBO.setRelationDO(resultBO.getRelationList().stream().filter(relation -> relation.getPlayerId().equals(playerId)).findFirst().orElse(null));
            if (null != resultBO.getRelationDO()) {
                resultBO.setPlayerBO(JSON.parseObject(resultBO.getRelationDO().getBizValue(), HoldemGamePlayerBO.class));
            }
        }
        resultBO.setRunningData(new HoldemActionRuntimeBO());
        return resultBO;
    }
}
