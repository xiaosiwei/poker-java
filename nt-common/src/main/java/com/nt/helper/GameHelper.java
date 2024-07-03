package com.nt.helper;

import com.google.common.collect.Maps;
import com.nt.common.enums.game.RoomType;
import com.nt.helper.processor.HoldemGameProcessor;
import com.nt.helper.processor.IGameProcessor;
import com.nt.model.bo.game.AbstractGameBO;
import com.nt.model.bo.game.GameSettlementBO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Component
public class GameHelper {
    private static final Map<RoomType, IGameProcessor> gameProcessorMap = Maps.newHashMap();
    @Resource
    private HoldemGameProcessor holdemGameProcessor;

    @PostConstruct
    public void initProcessorMap() {
        gameProcessorMap.put(RoomType.HOLDEM, holdemGameProcessor);
    }

    public GameSettlementBO doSettlement(Long gameId, Integer roomType, AbstractGameBO gameBO, List<GamePlayerRelationDO> relationDOList) {
        IGameProcessor gameProcessor = gameProcessorMap.get(RoomType.byCode(roomType));
        return gameProcessor.doSettlement(gameId, gameBO, relationDOList);
    }
}
