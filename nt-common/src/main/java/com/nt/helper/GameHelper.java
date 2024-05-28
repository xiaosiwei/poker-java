package com.nt.helper;

import com.google.common.collect.Maps;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.helper.processor.HoldemGameProcessor;
import com.nt.helper.processor.IGameProcessor;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.TableDO;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Map;

@Component
public class GameHelper {
    private static Map<RoomType, IGameProcessor> gameProcessorMap = Maps.newHashMap();
    @Resource
    private HoldemGameProcessor holdemGameProcessor;
    @Resource
    private GameRepository gameRepository;
    @Resource
    private TableRepository tableRepository;

    @PostConstruct
    public void initProcessorMap() {
        gameProcessorMap.put(RoomType.HOLDEM, holdemGameProcessor);
    }

    @Transactional(rollbackFor = Throwable.class)
    public void closeGame(Long gameId) {
        GameDO gameDO = gameRepository.getById(gameId);
        TableDO tableDO = tableRepository.getById(gameDO.getTableId());
        IGameProcessor gameProcessor = gameProcessorMap.get(RoomType.byCode(tableDO.getRoomType()));

        gameDO.setStatus(GameStatus.CLOSE.getCode());
        gameDO.setBizValue(gameProcessor.closeGame(gameDO));
        gameRepository.updateById(gameDO);
    }
}
