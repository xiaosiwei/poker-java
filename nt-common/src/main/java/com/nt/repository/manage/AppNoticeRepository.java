package com.nt.repository.manage;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.manage.domain.AppNoticeDO;

import java.util.List;

public interface AppNoticeRepository extends IService<AppNoticeDO> {

    List<AppNoticeDO> listShowHomeList();


}
