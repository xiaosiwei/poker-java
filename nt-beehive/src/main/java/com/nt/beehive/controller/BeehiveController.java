package com.nt.beehive.controller;

import com.nt.beehive.service.BeehiveService;
import com.nt.common.cache.CasCache;
import com.nt.common.response.RespModel;
import com.nt.model.req.beehive.*;
import com.nt.model.res.beehive.IsLivesResVO;
import com.nt.utils.SimpleSnowflake;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Slf4j
@RestController
@RequestMapping("/api/beehive")
@Api(value = "蜂巢接口", tags = "beehive")
public class BeehiveController {

    @Resource
    private BeehiveService beehiveService;

    @Resource
    private CasCache casCache;

    @PostMapping("/msg/send")
    @ApiOperation(value = "发送实时消息")
    public RespModel msgSend(@RequestBody SendMessageReqVO reqVO) {
        //如果ID为空则生成一个ID
        if (null == reqVO.getMessageId()) {
            reqVO.setMessageId(SimpleSnowflake.nextId());
        }
        //设置消息序号
        Long serialNo = casCache.increaseAndGet("TABLE_SERIAL_NO:" + reqVO.getTableId(), 1);
        reqVO.setSerialNo(serialNo);
        //发送消息
        beehiveService.msgSend(reqVO);
        return RespModel.success(null);
    }

    @PostMapping("/table/serialNo")
    @ApiOperation(value = "获取桌子消息ID")
    public RespModel msgSend(@RequestBody TableSerialNoReqVO reqVO) {
        return RespModel.success(casCache.get("TABLE_SERIAL_NO:" + reqVO.getTableId()));
    }

    @PostMapping("/close/channel")
    @ApiOperation(value = "断开连接")
    public RespModel closeChannel(@RequestBody CloseChannelReqVO reqVO) {
        beehiveService.closeChannel(reqVO.getUserIds());
        return RespModel.success(null);
    }

    @PostMapping("/live")
    @ApiOperation(value = "用户是否在线")
    public RespModel isLive(@RequestBody IsLiveReqVO reqVO) {
        return RespModel.success(beehiveService.isLive(reqVO));
    }

    @PostMapping("/lives")
    @ApiOperation(value = "用户是否在线（批量）")
    public RespModel isLives(@RequestBody IsLivesReqVO reqVO) {
        return RespModel.success(beehiveService.isLives(reqVO.getUserIds()));
    }

}
