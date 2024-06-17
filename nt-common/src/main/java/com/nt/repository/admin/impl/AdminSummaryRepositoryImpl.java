package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.admin.AdminSummaryRepository;
import com.nt.repository.admin.domain.AdminSummaryDO;
import com.nt.repository.admin.mapper.AdminSummaryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class AdminSummaryRepositoryImpl extends ServiceImpl<AdminSummaryMapper, AdminSummaryDO> implements AdminSummaryRepository {

}
