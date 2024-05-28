package com.nt.repository.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nt.repository.user.domain.AppUserDividendConfDO;

import java.util.List;

public interface AppUserDividendConfRepository extends IService<AppUserDividendConfDO> {

    AppUserDividendConfDO getByUserId(Long userId);

    List<AppUserDividendConfDO> getByUserIds(List<Long> userIds);

}
