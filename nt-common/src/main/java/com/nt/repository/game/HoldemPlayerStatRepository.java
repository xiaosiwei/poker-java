package com.nt.repository.game;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.game.domain.holdem.HoldemPlayerStatDO;

import java.time.LocalDateTime;
import java.util.List;

public interface HoldemPlayerStatRepository extends IService<HoldemPlayerStatDO> {

    List<HoldemPlayerStatDO> listByUserId(Long userId, Integer walletType, LocalDateTime minCreateTime);


}
