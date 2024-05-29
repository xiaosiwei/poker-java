package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.bo.PlayerActionBO;
import com.nt.repository.game.domain.PlayerActionDO;

import java.util.List;

public interface PlayerActionRepository extends IService<PlayerActionDO> {
    List<PlayerActionDO> listByGameId(Long gameId);

    List<PlayerActionDO> listByStatusListAndRoomType(List<Integer> statusList, Integer roomType);

    <T> List<PlayerActionBO<T>> listBOByGameId(Long gameId, Class<T> clazz);

}
