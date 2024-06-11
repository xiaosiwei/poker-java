package com.nt.controller;

import com.nt.model.req.game.TableListReqVO;
import com.nt.model.res.Holdem.HoldemTableListResVO;
import com.nt.model.res.HomeResVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Slf4j
@RestController
@RequestMapping("/api/home")
@Api(value = "主页相关接口", tags = "Home")
public class HomeController {

    @PostMapping("/basic")
    @ApiOperation(value = "首页基本信息")
    public HomeResVO basic() {
        // TODO: 2024/6/11 待实现
        return new HomeResVO();
    }

    @PostMapping("/table/list")
    @ApiOperation(value = "获取桌子列表")
    public List<HoldemTableListResVO> tableList(@RequestBody TableListReqVO reqVO) {
        // TODO: 2024/6/11 待实现
        return new ArrayList<>();
    }



}
