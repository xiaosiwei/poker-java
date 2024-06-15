package com.nt.repository.chain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.chain.domain.ChainUserWalletDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;


@Repository
public interface ChainUserWalletMapper extends BaseMapper<ChainUserWalletDO> {

    int addAmount(@Param("id") Long id, @Param("amount") BigDecimal amount);

    int subAmount(@Param("id") Long id, @Param("amount") BigDecimal amount);

}
