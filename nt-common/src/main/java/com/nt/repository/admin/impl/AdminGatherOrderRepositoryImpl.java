package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.common.enums.GatherOrderStatusEnum;
import com.nt.model.query.AdminGatherOrderQueryParam;
import com.nt.repository.admin.AdminGatherOrderRepository;
import com.nt.repository.admin.domain.AdminGatherOrderDO;
import com.nt.repository.admin.mapper.AdminGatherOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Repository
@Slf4j
public class AdminGatherOrderRepositoryImpl extends ServiceImpl<AdminGatherOrderMapper, AdminGatherOrderDO> implements AdminGatherOrderRepository {


    @Override
    public List<AdminGatherOrderDO> listByStatus(Collection<Integer> statusIntList) {
        LambdaQueryWrapper<AdminGatherOrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(AdminGatherOrderDO::getStatus, statusIntList);
        return list(wrapper);
    }

    @Override
    public IPage<AdminGatherOrderDO> pageByParam(AdminGatherOrderQueryParam param, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AdminGatherOrderDO> wrapper = buildWrapperByParam(param);
        IPage<AdminGatherOrderDO> pageParam = new Page<>(page, pageSize);
        return page(pageParam, wrapper);
    }

    private LambdaQueryWrapper<AdminGatherOrderDO> buildWrapperByParam(AdminGatherOrderQueryParam param) {
        LambdaQueryWrapper<AdminGatherOrderDO> result = new LambdaQueryWrapper<>();
        result.eq(Objects.nonNull(param.getProtocol()), AdminGatherOrderDO::getProtocol, param.getProtocol());
        result.ge(Objects.nonNull(param.getStartUpdateTime()), AdminGatherOrderDO::getCreateTime, param.getStartCreateTime());
        result.le(Objects.nonNull(param.getEndCreateTime()), AdminGatherOrderDO::getCreateTime, param.getEndCreateTime());;

        // 以updateTime为结束时间，所以要去判断成功状态
        if (Objects.nonNull(param.getStartUpdateTime()) || Objects.nonNull(param.getEndUpdateTime())) {
            result.eq(AdminGatherOrderDO::getStatus, GatherOrderStatusEnum.SUCCESS.getCode());
            result.ge(Objects.nonNull(param.getStartUpdateTime()), AdminGatherOrderDO::getUpdateTime, param.getStartUpdateTime());
            result.le(Objects.nonNull(param.getEndUpdateTime()), AdminGatherOrderDO::getUpdateTime, param.getEndUpdateTime());
        }
        return result;
    }
}
