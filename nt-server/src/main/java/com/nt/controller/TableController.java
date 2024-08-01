package com.nt.controller;

import com.nt.common.response.RespModel;
import com.nt.model.req.beehive.TableSerialNoReqVO;
import com.nt.utils.BeehiveUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/table")
@Api(value = "桌子的一些基本信息(游戏无关)", tags = "Table")
public class TableController {
    @Value("${newtoken.beehive.host:http://127.0.0.1:8761}")
    private String host;

    @PostMapping("/serialNo")
    @ApiOperation(value = "获取桌子消息ID")
    public Long tableSerialNo(@RequestBody TableSerialNoReqVO reqVO) {
        return BeehiveUtils.getTableSerialNo(host, reqVO);
    }
}
