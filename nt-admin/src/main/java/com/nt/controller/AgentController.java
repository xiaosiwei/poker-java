package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.AgentFacade;
import com.nt.model.req.admin.CreateSubAdminRequestVO;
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
@RequestMapping("/api/agent")
@Api(value = "Agent相关接口", tags = "Agent")
public class AgentController {
    @Resource
    private AgentFacade agentFacade;

    @PostMapping("/createOperator")
    @ApiOperation(value = "创建运营")
    @AuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean createOperator(@RequestBody CreateSubAdminRequestVO request) {
        return agentFacade.createOperator(request);
    }
}
