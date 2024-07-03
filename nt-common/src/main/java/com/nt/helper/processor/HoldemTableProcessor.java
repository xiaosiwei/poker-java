package com.nt.helper.processor;

import com.alibaba.fastjson2.JSON;
import com.nt.common.cache.ActionExpireCache;
import com.nt.common.cache.HoldemPlayerReadyCache;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.PlayerStatus;
import com.nt.common.enums.game.holdem.IncrStatus;
import com.nt.common.enums.game.holdem.PlayerExpireAction;
import com.nt.facade.WssFacade;
import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.bo.game.holdem.HoldemPlayerBO;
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
import com.nt.utils.BeehiveUtils;
import com.nt.utils.JacksonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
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
    private HoldemPlayerProcessor playerProcessor;
    @Resource
    private WssFacade wssFacade;
    @Resource
    private GameRepository gameRepository;

    @Resource
    private HoldemPlayerReadyCache playerReadyCache;

    @Resource
    private ActionExpireCache actionExpireCache;

    @Override
    @Transactional(rollbackFor = Throwable.class)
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
        HoldemWssMsgVO msgVO = gameProcessor.startGame(tableDO, tableRuleResVO, readyPlayerList);
        //删除就绪缓存
        playerReadyCache.remove(tableDO.getId().toString());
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

        List<Long> gamePlayerIds = new ArrayList<>();

        if (GameStatus.RUNNING.equalByCode(gameDO.getStatus())) { //游戏中才会返回游戏数据
            result.setGameResVO(gameProcessor.buildGameRes(gameDO));
            HoldemGameBO gameBO = JSON.parseObject(gameDO.getBizValue(), HoldemGameBO.class);

            List<HoldemPlayerResVO> allPlayerResList = playerProcessor.listPlayerResByGameId(gameDO.getId());
            //活跃用户为：未进行FOLD & 未ALL-IN
            List<HoldemPlayerResVO> activePlayers = allPlayerResList.stream()
                    .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getFolded()))
                    .filter(playerRes -> !BooleanUtils.toBoolean(playerRes.getHasAllIn()))
                    .collect(Collectors.toList());
            if (null != gameBO.getCurSeatNo() && !gameBO.getCurSeatNo().equals(-1)) {
                HoldemNextActionVO curActionVO = gameProcessor.buildHoldemNextActionVO(gameBO, activePlayers, gameBO.getCurSeatNo());
                curActionVO.setExpireMills(actionExpireCache.getExpireMills(PlayerExpireAction.FOLD, gameDO.getId(), gameBO.getIncrPlayerId()));
                result.setCurAction(curActionVO);
            }
            if (IncrStatus.BUYING.equalByCode(gameBO.getIncrStatus())) { //正在购买保险
                HoldemIncrActionVO incrActionVO = gameProcessor.buildHoldemIncrActionVO(gameBO, allPlayerResList);
                incrActionVO.setExpireMills(actionExpireCache.getExpireMills(PlayerExpireAction.NO_INCR, gameDO.getId(), gameBO.getIncrPlayerId()));
                result.setIncrAction(incrActionVO);
            }

            result.setPlayers(allPlayerResList);
            gamePlayerIds.addAll(allPlayerResList.stream().map(HoldemPlayerResVO::getId).collect(Collectors.toList()));
        }


        List<PlayerDO> allPlayerList = playerRepository.listAllByTableId(tableId);

        if (CollectionUtils.isNotEmpty(allPlayerList)) {
            allPlayerList = allPlayerList.stream().filter(ply -> !gamePlayerIds.contains(ply.getId())).collect(Collectors.toList());
        }

        List<PlayerDO> noGamePlayerList = allPlayerList;

        if (CollectionUtils.isNotEmpty(noGamePlayerList)) {
            //观战玩家
            result.setViewPlayers(noGamePlayerList.stream().filter(
                            o -> PlayerStatus.VIEW.equalByCode(o.getStatus()))
                    .map(play -> new HoldemPlayerResVO(play, null)).collect(Collectors.toList()));
            //添加坐下玩家
            result.getPlayers().addAll(noGamePlayerList.stream().filter(
                            o -> PlayerStatus.SIT_DOWN.equalByCode(o.getStatus()))
                    .map(play -> new HoldemPlayerResVO(play, null))
                    .collect(Collectors.toList()));
        }
        return result;
    }
}
