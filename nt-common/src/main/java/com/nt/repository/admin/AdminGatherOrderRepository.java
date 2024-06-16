package com.nt.repository.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.admin.domain.AdminGatherOrderDO;

import java.util.Collection;
import java.util.List;

public interface AdminGatherOrderRepository extends IService<AdminGatherOrderDO> {

    List<AdminGatherOrderDO> listByStatus(Collection<Integer> statusIntList);

}
