package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.admin.AdminSummaryRepository;
import com.nt.repository.admin.domain.AdminSummaryDO;
import com.nt.repository.admin.mapper.AdminSummaryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Repository
@Slf4j
public class AdminSummaryRepositoryImpl extends ServiceImpl<AdminSummaryMapper, AdminSummaryDO> implements AdminSummaryRepository {

    @Override
    public List<AdminSummaryDO> listByDayRange(Long adminUserId, LocalDate startDay, LocalDate endDay) {
        LambdaQueryWrapper<AdminSummaryDO> wrapper = new LambdaQueryWrapper<>();
        if (Objects.nonNull(adminUserId)) {
            wrapper.eq(AdminSummaryDO::getAdminUserId, adminUserId);
        }

        if (Objects.nonNull(startDay)) {
            wrapper.ge(AdminSummaryDO::getSummaryDay, startDay);
        }

        if (Objects.nonNull(endDay)) {
            wrapper.le(AdminSummaryDO::getSummaryDay, endDay);
        }

        return list(wrapper);
    }
}
