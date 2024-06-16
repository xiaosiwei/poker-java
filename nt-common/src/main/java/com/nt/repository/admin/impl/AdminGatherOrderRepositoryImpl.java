package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.admin.AdminGatherOrderRepository;
import com.nt.repository.admin.domain.AdminGatherOrderDO;
import com.nt.repository.admin.mapper.AdminGatherOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
@Slf4j
public class AdminGatherOrderRepositoryImpl extends ServiceImpl<AdminGatherOrderMapper, AdminGatherOrderDO> implements AdminGatherOrderRepository {


    @Override
    public List<AdminGatherOrderDO> listByStatus(Collection<Integer> statusIntList) {
        LambdaQueryWrapper<AdminGatherOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AdminGatherOrderDO::getStatus, statusIntList);
        return list(wrapper);
    }
}
