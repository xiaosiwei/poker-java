package com.nt.service;

import com.nt.common.enums.ProtocolTypeEnum;

/**
 * @Author tutu
 * @Date 2024/6/13
 **/
public interface ChainGatherService {

    /**
     * 归集指定用户地址
     *
     * @param userId   用户ID
     * @param protocolType 协议
     */
    Long doGather(Long userId, ProtocolTypeEnum protocolType);

}
