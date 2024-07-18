package com.nt.repository.game;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.common.enums.game.TableAction;
import com.nt.model.bo.PlayerActionBO;
import com.nt.repository.game.domain.PlayerActionDO;

import java.time.LocalDateTime;
import java.util.List;

public interface PlayerActionRepository extends IService<PlayerActionDO> {
    List<PlayerActionDO> listByGameId(Long gameId);

    IPage<PlayerActionDO> pageByTimeAndTableAction(Long adminUserId, Long userId, WalletTypeEnum walletType,
                                                   LocalDateTime start, LocalDateTime end, TableAction tableAction,
                                                   Integer page, Integer pageSize);
}
