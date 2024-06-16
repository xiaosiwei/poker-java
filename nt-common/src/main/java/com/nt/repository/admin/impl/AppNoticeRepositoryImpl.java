package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.admin.AppNoticeRepository;
import com.nt.repository.admin.domain.AppNoticeDO;
import com.nt.repository.admin.mapper.AppNoticeMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;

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

    @Override
    public IPage<AppNoticeDO> pageByParam(String title, Integer status, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppNoticeDO> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(AppNoticeDO::getTitle, title);
        }
        if (Objects.nonNull(status)) {
            wrapper.eq(AppNoticeDO::getStatus, status);
        }
        IPage<AppNoticeDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }
}
