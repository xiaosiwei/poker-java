package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.AdminFacade;
import com.nt.model.req.admin.CreateAgentRequestVO;
import com.nt.model.res.HomeResVO;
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
@RequestMapping("/api/admin")
@Api(value = "Admin相关接口", tags = "Admin")
public class AdminController {

    @Resource
    private AdminFacade adminFacade;

    @PostMapping("/basic")
    @ApiOperation(value = "首页基本信息")
    @AuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATION})
    public Boolean createAgent(@RequestBody CreateAgentRequestVO request) {
        return adminFacade.createAgent(request);
    }
}
