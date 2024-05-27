package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.user.AppUserDividendLogRepository;
import com.nt.repository.user.domain.AppUserDividendLogDO;
import com.nt.repository.user.mapper.AppUserDividendLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class AppUserDividendLogRepositoryImpl extends ServiceImpl<AppUserDividendLogMapper, AppUserDividendLogDO> implements AppUserDividendLogRepository {

}
