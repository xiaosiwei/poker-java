package com.nt.repository.wallet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nt.model.bo.OrderChainBO;
import com.nt.repository.wallet.domain.AppOrderChainDO;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AppOrderChainMapper extends BaseMapper<AppOrderChainDO> {

    List<OrderChainBO> getMinProcessingId();


}
