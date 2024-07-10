package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.StatFacade;
import com.nt.model.req.game.holdem.HoldemStatReqVO;
import com.nt.model.res.Holdem.HoldemStatResVO;
import com.nt.utils.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Slf4j
@RestController
@RequestMapping("/api/stat")
@Api(value = "战绩相关接口", tags = "Stat")
public class StatController {

    @Resource
    private StatFacade statFacade;

    @PostMapping("/holdem")
    @ApiOperation(value = "德州统计信息")
    @AuthRequired(userTypes = UserTypeEnum.NORMAL)
    public HoldemStatResVO stat4Holdem(HoldemStatReqVO reqVO){
        return statFacade.stat4Holdem(ServletUtils.getUserLogin(), reqVO);
    }

}
