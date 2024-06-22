package com.nt.repository.wallet;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.bo.OrderChainBO;
import com.nt.model.query.AppOrderChainQueryParam;
import com.nt.repository.wallet.domain.AppOrderChainDO;

import java.time.LocalDateTime;
import java.util.List;

public interface AppOrderChainRepository extends IService<AppOrderChainDO> {

    AppOrderChainDO getByOrderNo(Long orderNo);

    boolean updateStatusById(Long id, String transHash, Integer oldStatus, Integer newStatus, String remark);

    List<OrderChainBO> getMinProcessingId();

    int countProcessingByQueueId(Long queueId);

    List<AppOrderChainDO> listByToAddrAndType(String toAddr, Integer type, Integer status, Integer limit);

    List<AppOrderChainDO> listByUserIdAndType(Long userId, Integer type, Integer status, Integer limit);

    IPage<AppOrderChainDO> pageByParam(AppOrderChainQueryParam param, Integer page, Integer pageSize);

    Long countByUserId(Long userId, Integer orderType, LocalDateTime minCreateTime, LocalDateTime maxCreateTime,
                       Integer status);

}
