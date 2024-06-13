package com.nt.service.impl;

import com.nt.repository.user.AppUserDividendConfRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.repository.user.domain.AppUserDividendConfDO;
import com.nt.service.AppUserDividendConfService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class AppUserDividendConfServiceImpl implements AppUserDividendConfService {

    @Resource
    private AppUserDividendConfRepository userDividendConfRepository;

    @Override
    public AppUserDividendConfDO getByUserId(Long userId) {
        return userDividendConfRepository.getByUserId(userId);
    }

    @Override
    public List<AppUserDividendConfDO> getByUserIds(List<Long> userIds) {
        return userDividendConfRepository.getByUserIds(userIds);
    }

    @Override
    public void create(AppUserDO userDO, BigDecimal dividendRate) {
        AppUserDividendConfDO confDO = new AppUserDividendConfDO();
        confDO.setAdminUserId(userDO.getAdminUserId());
        confDO.setUserId(userDO.getId());
        confDO.setUserType(userDO.getUserType());
        confDO.setDividendRate(dividendRate);
        userDividendConfRepository.save(confDO);
    }
}
