package com.nt.helper;

import com.nt.common.enums.game.RoomType;
import com.nt.helper.player.HoldemPlayerProcessor;
import com.nt.helper.player.IPlayerProcessor;
import com.nt.repository.game.RoomRepository;
import com.nt.repository.game.domain.RoomDO;
import com.nt.repository.game.domain.TableDO;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class PlayerHelper {
    private final Map<RoomType, IPlayerProcessor> processorMap = new HashMap<>();
    @Resource
    private HoldemPlayerProcessor holdemPlayerProcessor;

    @Resource
    private RoomRepository roomRepository;

    @PostConstruct
    public void initProcessorMap() {
        processorMap.put(RoomType.HOLDEM, holdemPlayerProcessor);
    }

    public void initPlayer(Long userId, TableDO tableDO, BigDecimal buyInAmount) {
        RoomDO roomDO = roomRepository.getById(tableDO.getRoomId());
        RoomType roomType = RoomType.byCode(roomDO.getRoomType());

        // 先初始化通用参数


        IPlayerProcessor playerProcessor = processorMap.get(roomType);

    }
}
