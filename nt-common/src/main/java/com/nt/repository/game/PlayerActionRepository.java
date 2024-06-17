package com.nt.repository.game;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.model.bo.PlayerActionBO;
import com.nt.repository.game.domain.PlayerActionDO;

import java.time.LocalDateTime;
import java.util.List;

public interface PlayerActionRepository extends IService<PlayerActionDO> {
    List<PlayerActionDO> listByGameId(Long gameId);

    List<PlayerActionDO> listByStatusListAndRoomType(List<Integer> statusList, Integer roomType);

    <T> List<PlayerActionBO<T>> listBOByGameId(Long gameId, Class<T> clazz);

    IPage<PlayerActionDO> pageByTime(Long adminUserId, Long userId, WalletTypeEnum walletType,
                                     LocalDateTime start, LocalDateTime end, Integer page, Integer pageSize);
}
