package com.nt.service.impl;

import com.nt.common.enums.DividendLogStatus;
import com.nt.repository.user.AppUserDividendLogRepository;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.service.AppUserDividendLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class AppUserDividendLogServiceImpl implements AppUserDividendLogService {

    @Resource
    private AppUserDividendLogRepository dividendLogRepository;

    @Override
    public void saveBatch(List<AppUserDividendLogDO> dividendLogList) {
        dividendLogRepository.saveBatch(dividendLogList);
    }

    @Override
    public List<AppUserDividendLogDO> listByStatus(DividendLogStatus status, int limit) {
        return dividendLogRepository.listByStatus(status, limit);
    }

    @Override
    public void updateById(AppUserDividendLogDO updateLog) {
        dividendLogRepository.updateById(updateLog);
    }
}
