package com.nt.repository.chain;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.chain.domain.ChainEventLogDO;

import java.util.List;

public interface ChainEventLogRepository extends IService<ChainEventLogDO> {

    List<String> exist(List<String> transactionHashes, String eventType);

    List<ChainEventLogDO> listByStatus(Integer status, Integer limit);

}
