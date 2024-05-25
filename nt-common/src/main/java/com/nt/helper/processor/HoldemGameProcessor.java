package com.nt.helper.processor;

import com.nt.model.bo.game.holdem.HoldemGameBO;
import com.nt.model.res.Holdem.HoldemGameResVO;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.utils.JacksonUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class HoldemGameProcessor implements IGameProcessor {
    @Resource
    private GameRepository gameRepository;

    public HoldemGameResVO buildGameRes(Long gameId) {
        GameDO gameDO = gameRepository.getById(gameId);
        HoldemGameResVO result = new HoldemGameResVO();
        HoldemGameBO gameBO = JacksonUtils.parseObject(gameDO.getBizValue(), HoldemGameBO.class);
        BeanUtils.copyProperties(gameBO, result);

        result.setRoomId(gameDO.getRoomId());
        result.setTableId(gameDO.getTableId());
        result.setStatus(gameDO.getStatus());

        return result;
    }
}
