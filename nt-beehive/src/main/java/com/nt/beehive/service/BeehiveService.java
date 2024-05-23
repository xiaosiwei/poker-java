package com.nt.beehive.service;

import com.nt.model.req.beehive.IsLiveReqVO;
import com.nt.model.req.beehive.SendMessageReqVO;
import com.nt.model.res.beehive.IsLivesResVO;

import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
public interface BeehiveService {
    void msgSend(SendMessageReqVO reqVO);

    void closeChannel(List<Long> userIds);

    Boolean isLive(IsLiveReqVO reqVO);

    IsLivesResVO isLives(List<Long> userIds);
}
