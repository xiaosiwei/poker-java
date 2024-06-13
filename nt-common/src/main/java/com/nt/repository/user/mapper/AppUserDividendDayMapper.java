package com.nt.repository.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.user.domain.AppUserDividendDayDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface AppUserDividendDayMapper extends BaseMapper<AppUserDividendDayDO> {

    int addAmount(@Param("id") Long id, @Param("amount") BigDecimal amount);

}
