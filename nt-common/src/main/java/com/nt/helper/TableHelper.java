package com.nt.helper;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.game.RoomType;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.TableType;
import com.nt.facade.WssFacade;
import com.nt.helper.processor.HoldemPlayerProcessor;
import com.nt.helper.processor.HoldemTableProcessor;
import com.nt.helper.processor.ITableProcessor;
import com.nt.model.dto.HoldemPlayerReadyDTO;
import com.nt.model.req.game.TableRuleReqVO;
import com.nt.model.res.Holdem.HoldemWssMsgVO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.PlayerRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.PlayerDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class TableHelper {
    private final Map<RoomType, ITableProcessor> tableProcessorMap = new HashMap<>();
    @Resource
    private HoldemTableProcessor holdemTableProcessor;
    @Resource
    private TableRepository tableRepository;
    @Resource
    private RuleHelper ruleHelper;
    @Resource
    private PlayerRepository playerRepository;
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;

    @PostConstruct
    public void initTableProcessorMap() {
        tableProcessorMap.put(RoomType.HOLDEM_NORMAL, holdemTableProcessor);
    }

    public void startGame(TableDO tableDO, HoldemPlayerReadyDTO readyDTO) {
        ITableProcessor tableProcessor = tableProcessorMap.get(RoomType.byCode(tableDO.getRoomType()));

        List<PlayerDO> playerList = playerRepository.listOnTableByTableId(tableDO.getId());

        if (!this.checkTable(tableDO)) {
            return;
        }
        Set<Long> readyPlayerIds = null == readyDTO ? null : readyDTO.getPlayerIds();
        if (CollectionUtils.isEmpty(playerList) || CollectionUtils.isEmpty(readyPlayerIds)) {
            log.warn("Game Start -> this tab has no users，table:{}, readyDTO={}", JSON.toJSONString(tableDO), JSON.toJSONString(readyDTO));
            return;
        }
        List<PlayerDO> noReadyList = playerList.stream().filter(player -> !readyPlayerIds.contains(player.getId()))
                .collect(Collectors.toList());
        //用户没有就绪则离场
        if (CollectionUtils.isNotEmpty(noReadyList)) {
            for (PlayerDO playerDO : noReadyList) {
                holdemPlayerProcessor.playerLeave(tableDO, playerDO);
            }
        }
        //就绪玩家列表
        List<PlayerDO> readyPlayerList = playerList.stream().filter(player -> readyPlayerIds.contains(player.getId()))
                .collect(Collectors.toList());
        if (readyPlayerList.size() < 2) {
            log.warn("Game Start -> this table user num less 2，table:{}", JSON.toJSONString(tableDO));
            return;
        }
        tableProcessor.startGame(tableDO, readyPlayerList);
    }

    public Integer nextTableNo(Long adminUserId, Integer roomType) {
        Random random = new Random(System.currentTimeMillis());
        while (true) {
            int randomNumber = 9000 + random.nextInt(1000);
            TableDO tableDO = tableRepository.getOneByTableNo(adminUserId, roomType, randomNumber);
            if (Objects.isNull(tableDO)) {
                return randomNumber;
            }
        }
    }

    public boolean checkTable(TableDO tableDO) {
        if (null == tableDO) {
            log.warn("auto start game -> unknow table");
            return false;
        }

        if (!TableStatus.OPEN.equalByCode(tableDO.getStatus())) {
            log.warn("auto start game -> table is not running, tableId={}", tableDO.getId());
            return false;
        }

        if (TableType.TURBO_DOLLAR.equalByCode(tableDO.getTableType()) && tableDO.getCurPlayerNum().compareTo(tableDO.getTablePlayerNumLimit()) < 0) {
            log.warn("auto start game -> fast table player is no full, tableId={}, curPlayerNum={}, playerNumLimit={}",
                    tableDO.getId(), tableDO.getCurPlayerNum(), tableDO.getTablePlayerNumLimit());
            return false;
        }
        return true;
    }
}
