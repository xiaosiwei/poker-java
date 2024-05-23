package com.nt.repository.wallet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.wallet.domain.AppChargeWalletDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;


@Repository
public interface AppChargeWalletMapper extends BaseMapper<AppChargeWalletDO> {

    void addAmount(@Param("id") Long id, @Param("amount") BigDecimal amount);

    void subAmount(@Param("id") Long id, @Param("amount") BigDecimal amount);

}
