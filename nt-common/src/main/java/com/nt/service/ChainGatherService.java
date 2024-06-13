package com.nt.service;

/**
 * @Author tutu
 * @Date 2024/6/13
 **/
public interface ChainGatherService {

    /**
     * 归集指定用户地址
     *
     * @param userId   用户ID
     * @param protocol 协议
     */
    void doGather(Long userId, Integer protocol);

}
