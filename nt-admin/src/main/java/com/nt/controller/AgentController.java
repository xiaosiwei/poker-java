package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.AgentFacade;
import com.nt.facade.SummaryFacade;
import com.nt.model.req.admin.AdminSummaryRequestVO;
import com.nt.model.req.admin.CreateSubAdminRequestVO;
import com.nt.model.res.admin.AdminSummaryResVO;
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
    @Resource
    private SummaryFacade summaryFacade;

    @PostMapping("/createOperator")
    @ApiOperation(value = "创建运营")
    @AuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean createOperator(@RequestBody CreateSubAdminRequestVO request) {
        return agentFacade.createOperator(request);
    }

    @PostMapping("/summary")
    @ApiOperation(value = "汇总")
    @AuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public AdminSummaryResVO summary(@RequestBody AdminSummaryRequestVO request) {
        return summaryFacade.requestSummary(request);
    }
}
