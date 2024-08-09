package com.nt.repository.game;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.model.query.GameQueryParam;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.PlayerDO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface GameRepository extends IService<GameDO> {
    boolean updateStatus(Long id, Integer oldStatus, Integer newStatus);

    Long countByTime(Long adminUserId, WalletTypeEnum walletType, LocalDateTime start, LocalDateTime end);

    IPage<GameDO> pageByParam(GameQueryParam param, Integer page, Integer pageSize);

    GameDO getLastByTableId(Long tableId);

    List<GameDO> listByStatus(Integer status);

}
