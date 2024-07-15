package com.nt.controller;

import com.nt.common.filter.AuthRequired;
import com.nt.facade.HomeFacade;
import com.nt.model.req.game.TableListReqVO;
import com.nt.model.res.Holdem.HoldemTableListResVO;
import com.nt.model.res.HomeResVO;
import com.nt.utils.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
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

    @Resource
    private HomeFacade homeFacade;

    @PostMapping("/basic")
    @ApiOperation(value = "首页基本信息")
    public HomeResVO basic() {
        return homeFacade.basic();
    }

    @PostMapping("/table/list")
    @ApiOperation(value = "获取桌子列表")
    @AuthRequired
    public List<HoldemTableListResVO> tableList(@RequestBody TableListReqVO reqVO) {
        return homeFacade.tableList(ServletUtils.getUserLogin(), reqVO);
    }

}
