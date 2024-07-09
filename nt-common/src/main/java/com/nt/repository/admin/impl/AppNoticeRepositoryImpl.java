package com.nt.repository.admin.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.model.query.AppNoticeListQueryParam;
import com.nt.repository.admin.AppNoticeRepository;
import com.nt.repository.admin.domain.AppNoticeDO;
import com.nt.repository.admin.mapper.AppNoticeMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import com.nt.common.enums.AppNoticeSortStatusEnum;
import com.nt.common.enums.AppNoticeSortTypeEnum;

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
    public IPage<AppNoticeDO> pageByParam(AppNoticeListQueryParam appNoticeListQueryParam, Integer page, Integer pageSize) {
        LambdaQueryWrapper<AppNoticeDO> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(appNoticeListQueryParam.getTitle())) {
            wrapper.like(AppNoticeDO::getTitle, appNoticeListQueryParam.getTitle());
        }
        if (Objects.nonNull(appNoticeListQueryParam.getStatus())) {
            wrapper.eq(AppNoticeDO::getStatus, appNoticeListQueryParam.getStatus());
        }
       //排序
        if(Objects.equals(appNoticeListQueryParam.getSortStatus(),AppNoticeSortStatusEnum.ORDER_BY_ASC.getCode()))
        {
          if(Objects.equals(appNoticeListQueryParam.getSortType(),AppNoticeSortTypeEnum.ORDER_BY_CREATE.getCode()))
              wrapper.orderByAsc(AppNoticeDO::getCreateTime);
          else if(Objects.equals(appNoticeListQueryParam.getSortType(),AppNoticeSortTypeEnum.ORDER_BY_UPDATE.getCode()))
              wrapper.orderByAsc(AppNoticeDO::getUpdateTime);
          else
              wrapper.orderByAsc(AppNoticeDO::getWeight);
        }
        else{
            if(Objects.equals(appNoticeListQueryParam.getSortType(),AppNoticeSortTypeEnum.ORDER_BY_CREATE.getCode()))
                wrapper.orderByDesc(AppNoticeDO::getCreateTime);
            else if(Objects.equals(appNoticeListQueryParam.getSortType(),AppNoticeSortTypeEnum.ORDER_BY_UPDATE.getCode()))
                wrapper.orderByDesc(AppNoticeDO::getUpdateTime);
            else
                wrapper.orderByDesc(AppNoticeDO::getWeight);
        }

        IPage<AppNoticeDO> paramPage = new Page<>(page, pageSize);
        return this.page(paramPage, wrapper);
    }

    @Override
    public List<AppNoticeDO> listAllEnable() {
        LambdaQueryWrapper<AppNoticeDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppNoticeDO::getStatus, 1);
        wrapper.orderByDesc(AppNoticeDO::getShowHome)
                .orderByDesc(AppNoticeDO::getWeight);
        return list(wrapper);
    }
}
