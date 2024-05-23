package com.nt.repository.wallet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.repository.wallet.domain.AppUserWalletDO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;


@Repository
public interface AppUserWalletMapper extends BaseMapper<AppUserWalletDO> {

    int add(@Param("id") Long id, @Param("amount") BigDecimal amount);

    int sub(@Param("id") Long id, @Param("amount") BigDecimal amount);

}
