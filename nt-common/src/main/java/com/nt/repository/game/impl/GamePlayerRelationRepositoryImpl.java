package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.game.GamePlayerRelationRepository;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.mapper.GameMapper;
import com.nt.repository.game.mapper.GamePlayerRelationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Objects;

@Repository
@Slf4j
public class GamePlayerRelationRepositoryImpl extends ServiceImpl<GamePlayerRelationMapper, GamePlayerRelationDO> implements GamePlayerRelationRepository {
    @Override
    public Integer countByGameId(Long gameId) {
        LambdaUpdateWrapper<GamePlayerRelationDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(GamePlayerRelationDO::getGameId, gameId);
        Long result = count(wrapper);
        if (Objects.isNull(result)) {
            return 0;
        }

        return result.intValue();
    }
}
