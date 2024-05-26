package com.nt.helper;

import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.common.enums.game.TableStatus;
import com.nt.helper.processor.HoldemTableProcessor;
import com.nt.helper.processor.ITableProcessor;
import com.nt.model.req.game.TableRuleReqVO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.domain.TableDO;
import com.nt.repository.game.domain.TableRuleDO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

@Component
public class TableHelper {
    private final Map<RoomType, ITableProcessor> tableProcessorMap = new HashMap<>();
    @Resource
    private HoldemTableProcessor holdemTableProcessor;
    @Resource
    private TableRepository tableRepository;
    @Resource
    private RuleHelper ruleHelper;
    @Resource
    private GameRepository gameRepository;

    @PostConstruct
    public void initTableProcessorMap() {
        tableProcessorMap.put(RoomType.HOLDEM, holdemTableProcessor);
    }

    public TableDO createTable(Long userId, String password, TableRuleReqVO tableRuleReqVO, RoomDO roomDO) {
        // table通用字段
        TableDO tableDO = new TableDO();
        tableDO.setRoomId(roomDO.getId());
        // 自定义桌号
        tableDO.setTableNo(nextTableNo());
        if (StringUtils.isNotBlank(password)) {
            tableDO.setOwnerUserId(userId);
            tableDO.setIsSelfDefinition(1);
            tableDO.setPassword(password);
        }

        tableRepository.save(tableDO);

        // 创建相关运行时rule
        TableRuleDO tableRuleDO = ruleHelper.createTableRule(tableRuleReqVO, tableDO);
        tableDO.setTableRuleId(tableRuleDO.getId());
        tableRepository.updateById(tableDO);

        return tableDO;
    }

    public void notifyTableAll(Long tableId) {
        TableDO tableDO = tableRepository.getById(tableId);
        ITableProcessor tableProcessor = tableProcessorMap.get(tableDO.getRoomType());
        tableProcessor.notifyTableAll(tableDO);

        // TODO: 相关的action设为 notified
    }

    @Transactional(rollbackFor = Throwable.class)
    public void startGame(TableDO tableDO) {
        GameDO gameDO = gameRepository.getById(tableDO.getGameId());
        // 桌上的游戏正在运行中
        if (GameStatus.RUNNING.equalByCode(gameDO.getStatus()) && TableStatus.RUNNING.equalByCode(tableDO.getStatus())) {
            return;
        }

        // TODO
        ITableProcessor tableProcessor = tableProcessorMap.get(tableDO.getRoomType());
        GameDO newGame = new GameDO();
        newGame.setRoomId(tableDO.getRoomId());
        newGame.setTableId(tableDO.getId());
        newGame.setStatus(GameStatus.RUNNING.getCode());

        tableProcessor.startGame(tableDO, newGame);

        notifyTableAll(tableDO.getId());
    }

    private Integer nextTableNo() {
        Random random = new Random(System.currentTimeMillis());
        while (true) {
            int randomNumber = 9000 + random.nextInt(1000);
            TableDO tableDO = tableRepository.getOneByTableNo(randomNumber);
            if (Objects.isNull(tableDO)) {
                return randomNumber;
            }
        }
    }
}
