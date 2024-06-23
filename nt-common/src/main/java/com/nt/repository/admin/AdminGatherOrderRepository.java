package com.nt.repository.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.query.AdminGatherOrderQueryParam;
import com.nt.repository.admin.domain.AdminGatherOrderDO;

import java.util.Collection;
import java.util.List;

public interface AdminGatherOrderRepository extends IService<AdminGatherOrderDO> {

    List<AdminGatherOrderDO> listByStatus(Collection<Integer> statusIntList);

    IPage<AdminGatherOrderDO> pageByParam(AdminGatherOrderQueryParam param, Integer page, Integer pageSize);
}
