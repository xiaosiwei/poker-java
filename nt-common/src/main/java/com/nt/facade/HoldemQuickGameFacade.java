package com.nt.facade;

import com.nt.common.cache.HoldemQuickGamePlayerQueue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author tutu
 * @Date 2024/5/29
 **/
@Component
@Slf4j
public class HoldemQuickGameFacade {

    @Resource
    private HoldemQuickGamePlayerQueue quickGamePlayerQueue;




}
