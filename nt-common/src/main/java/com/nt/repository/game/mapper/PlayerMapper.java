package com.nt.repository.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.game.domain.PlayerDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;


@Repository
public interface PlayerMapper extends BaseMapper<PlayerDO> {

    int addChipAmount(@Param("playerId") Long playerId, @Param("amount") BigDecimal amount);

    int subChipAmount(@Param("playerId") Long playerId, @Param("amount") BigDecimal amount);
}
