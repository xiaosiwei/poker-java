package com.nt.repository.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminSummaryDO;

import java.time.LocalDate;
import java.util.List;

public interface AdminSummaryRepository extends IService<AdminSummaryDO> {

    List<AdminSummaryDO> listByDayRange(Long adminUserId, LocalDate startDay, LocalDate endDay);
}
