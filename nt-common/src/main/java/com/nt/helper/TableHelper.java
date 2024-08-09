package com.nt.helper;

import com.nt.common.enums.game.RoomType;
import com.nt.common.enums.game.TableStatus;
import com.nt.common.enums.game.holdem.TableType;
import com.nt.helper.processor.HoldemTableProcessor;
import com.nt.helper.processor.ITableProcessor;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.TableDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

@Component
@Slf4j
public class TableHelper {
    private final Map<RoomType, ITableProcessor> tableProcessorMap = new HashMap<>();
    @Resource
    private HoldemTableProcessor holdemTableProcessor;
    @Resource
    private TableRepository tableRepository;

    @Resource
    private GameRepository gameRepository;

    @PostConstruct
    public void initTableProcessorMap() {
        tableProcessorMap.put(RoomType.HOLDEM_NORMAL, holdemTableProcessor);
    }

    public void startGame(TableDO tableDO) {
        ITableProcessor tableProcessor = tableProcessorMap.get(RoomType.byCode(tableDO.getRoomType()));
        if (!this.checkTable(tableDO)) {
            return;
        }
        tableProcessor.startGame(tableDO);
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

        GameDO gameDO = gameRepository.getLastByTableId(tableDO.getId());
        if (null != gameDO) {
            LocalDateTime lastUpdateTime = null == gameDO.getUpdateTime() ? gameDO.getCreateTime() : gameDO.getUpdateTime();
            // 默认5秒播放动画时间
            LocalDateTime canStartTime = lastUpdateTime.plusSeconds(5);
            if (canStartTime.isAfter(LocalDateTime.now())) {
                log.warn("auto start game -> need wait pre game completed, tableId={}", tableDO.getId());
                return false;
            }
        }
        return true;
    }
}
