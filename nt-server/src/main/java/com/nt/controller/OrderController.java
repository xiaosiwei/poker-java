package com.nt.controller;

import com.nt.common.enums.OrderChainStatusEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.model.res.OrderCheckResVO;
import com.nt.service.AppOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@Slf4j
@RestController
@RequestMapping("/api/order")
@Api(value = "订单相关接口", tags = "Order")
public class OrderController {

    @Resource
    private AppOrderService appOrderService;

    @PostMapping("/check/{orderNo}")
    @ApiOperation(value = "确认订单状态")
    @AuthRequired
    public OrderCheckResVO check(@PathVariable Long orderNo) {
        OrderChainStatusEnum orderChainStatusEnum = appOrderService.getOrderStatus(orderNo);
        return new OrderCheckResVO(orderNo, orderChainStatusEnum.code());
    }

}
