package com.nt.controller;

import com.nt.facade.TableFacade;
import com.nt.model.req.game.BuyInCreateReqVO;
import com.nt.model.req.game.TableActionReqVO;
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
    @ApiOperation(value = "用户加入桌子")
    public Boolean buyIn(@RequestBody BuyInCreateReqVO request) {
        // TODO: 用户相关
        return tableFacade.buyIn(request);
    }

    @PostMapping("/table/quit")
    @ApiOperation(value = "用户退出桌子")
    public Boolean quit(@RequestBody TableActionReqVO request) {
        return tableFacade.quit(request);
    }
}
