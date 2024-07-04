package com.nt.repository.user.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nt.repository.user.AppUserExtRepository;
import com.nt.repository.user.domain.AppUserExtDO;
import com.nt.repository.user.mapper.AppUserExtMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class AppUserExtRepositoryImpl extends ServiceImpl<AppUserExtMapper, AppUserExtDO> implements AppUserExtRepository {

}
