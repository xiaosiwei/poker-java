package com.nt.repository.manage.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.manage.AppNoticeRepository;
import com.nt.repository.manage.domain.AppNoticeDO;
import com.nt.repository.manage.mapper.AppNoticeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Slf4j
public class AppNoticeRepositoryImpl extends ServiceImpl<AppNoticeMapper, AppNoticeDO> implements AppNoticeRepository {

    @Override
    public List<AppNoticeDO> listShowHomeList() {
        LambdaQueryWrapper<AppNoticeDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppNoticeDO::getShowHome, 1)
                .eq(AppNoticeDO::getStatus, 1);
        wrapper.orderByDesc(AppNoticeDO::getWeight);
        return list(wrapper);
    }
}
