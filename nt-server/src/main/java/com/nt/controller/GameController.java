package com.nt.controller;

import com.nt.facade.TableFacade;
import com.nt.model.req.holdem.BuyInCreateReqVO;
import com.nt.model.res.Holdem.RoomInfoResVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/api/game")
@Api(value = "订单相关接口", tags = "Order")
public class GameController {
    @Resource
    private TableFacade tableFacade;
    @PostMapping("/table/buyIn")
    @ApiOperation(value = "用户加入房间")
    public RoomInfoResVO buyIn(@RequestBody BuyInCreateReqVO request) {
        // TODO: 用户相关
        return tableFacade.buyIn(request);
    }
}
