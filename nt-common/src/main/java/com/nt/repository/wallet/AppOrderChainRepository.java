package com.nt.repository.wallet;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.bo.OrderChainBO;
import com.nt.repository.wallet.domain.AppOrderChainDO;

import java.util.List;

public interface AppOrderChainRepository extends IService<AppOrderChainDO> {

    AppOrderChainDO getByOrderNo(Long orderNo);

    boolean updateStatusById(Long id, String transHash, Integer oldStatus, Integer newStatus, String remark);

    List<OrderChainBO> getMinProcessingId();

    int countProcessingByQueueId(Long queueId);

    List<AppOrderChainDO> listByToAddrAndType(String toAddr, Integer type, Integer status, Integer limit);

    List<AppOrderChainDO> listByUserIdAndType(Long userId, Integer type, Integer status, Integer limit);

}
