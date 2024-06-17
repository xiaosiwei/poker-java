package com.nt.helper;

import com.google.common.collect.Maps;
import com.nt.common.enums.game.GameStatus;
import com.nt.common.enums.game.RoomType;
import com.nt.helper.processor.HoldemGameProcessor;
import com.nt.helper.processor.IGameProcessor;
import com.nt.model.res.Holdem.HoldemWssWinnerMsgVO;
import com.nt.repository.game.TableRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.TableDO;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Map;

@Component
public class GameHelper {
    private static final Map<RoomType, IGameProcessor> gameProcessorMap = Maps.newHashMap();
    @Resource
    private HoldemGameProcessor holdemGameProcessor;
    @Resource
    private TableRepository tableRepository;

    @PostConstruct
    public void initProcessorMap() {
        gameProcessorMap.put(RoomType.HOLDEM, holdemGameProcessor);
    }

    public HoldemWssWinnerMsgVO closeGame(GameDO gameDO) {
        //游戏更新为关闭状态
        gameDO.setStatus(GameStatus.CLOSE.getCode());
        TableDO tableDO = tableRepository.getById(gameDO.getTableId());
        IGameProcessor gameProcessor = gameProcessorMap.get(RoomType.byCode(tableDO.getRoomType()));
        return gameProcessor.closeGame(gameDO);
    }
}
