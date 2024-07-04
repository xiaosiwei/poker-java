package com.nt.service.impl;

import com.nt.repository.user.AppUserExtRepository;
import com.nt.service.AppUserRiskControlService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author tutu
 * @Date 2024/6/13
 **/
@Slf4j
@Service
public class AppUserRiskControlServiceImpl implements AppUserRiskControlService {

    @Resource
    private AppUserExtRepository appUserExtRepository;

}
