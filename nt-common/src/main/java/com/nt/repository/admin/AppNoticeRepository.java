package com.nt.repository.admin;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.admin.domain.AppNoticeDO;

import java.util.List;

public interface AppNoticeRepository extends IService<AppNoticeDO> {

    List<AppNoticeDO> listShowHomeList();


}
