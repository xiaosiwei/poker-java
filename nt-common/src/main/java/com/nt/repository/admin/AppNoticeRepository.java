package com.nt.repository.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.model.query.AppNoticeListQueryParam;
import com.nt.repository.admin.domain.AppNoticeDO;

import java.util.List;

public interface AppNoticeRepository extends IService<AppNoticeDO> {

    List<AppNoticeDO> listShowHomeList();


    IPage<AppNoticeDO> pageByParam(AppNoticeListQueryParam appNoticeListQueryParam, Integer page, Integer pageSize);

    List<AppNoticeDO> listAllEnable();


}
