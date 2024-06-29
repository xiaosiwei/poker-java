package com.nt.repository.game.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.nt.common.enums.WalletTypeEnum;
import com.nt.repository.game.GamePlayerRelationRepository;
import com.nt.repository.game.GameRepository;
import com.nt.repository.game.domain.GameDO;
import com.nt.repository.game.domain.GamePlayerRelationDO;
import com.nt.repository.game.mapper.GameMapper;
import com.nt.repository.game.mapper.GamePlayerRelationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Repository
@Slf4j
public class GamePlayerRelationRepositoryImpl extends ServiceImpl<GamePlayerRelationMapper, GamePlayerRelationDO> implements GamePlayerRelationRepository {
    @Resource
    private GamePlayerRelationMapper gamePlayerRelationMapper;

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

    @Override
    public Long countByUserIdAndTime(Long userId, WalletTypeEnum walletType, LocalDateTime start, LocalDateTime end) {
        LambdaUpdateWrapper<GamePlayerRelationDO> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(GamePlayerRelationDO::getUserId, userId);
        wrapper.eq(Objects.nonNull(walletType), GamePlayerRelationDO::getWalletType, walletType.getCode());
        wrapper.ge(Objects.nonNull(start), GamePlayerRelationDO::getCreateTime, start);
        wrapper.le(Objects.nonNull(end), GamePlayerRelationDO::getCreateTime, end);

        return count(wrapper);
    }

    /**
     * 统计游戏的玩家数
     * @param gameIds
     * @return
     */
    @Override
    public Map<Long, Long> countByGameIds(List<Long> gameIds) {
        List<Map<String, Object>> resultList = gamePlayerRelationMapper.countByIds(gameIds);
        Map<Long, Long> result = Maps.newHashMap();
        for (Map<String, Object> row : resultList) {
            Long gameId = (Long) row.get("game_id");
            Long count = (Long) row.get("count");
            result.put(gameId, count);
        }
        return result;
    }
}
