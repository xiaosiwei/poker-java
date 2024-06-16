package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.AdminFacade;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.AppNoticeListRequestVO;
import com.nt.model.req.admin.CreateAgentRequestVO;
import com.nt.model.req.admin.CreateSubAdminRequestVO;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.AppNoticeResVO;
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

    @PostMapping("/createAgent")
    @ApiOperation(value = "创建agent")
    @AuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public Boolean createAgent(@RequestBody CreateAgentRequestVO request) {
        return adminFacade.createAgent(request);
    }

    @PostMapping("/createOperator")
    @ApiOperation(value = "创建运营")
    @AuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean createOperator(@RequestBody CreateSubAdminRequestVO request) {
        return adminFacade.createOperator(request);
    }
}
