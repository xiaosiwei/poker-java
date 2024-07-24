package com.nt.controller;

import com.nt.common.enums.OrderChainType;
import com.nt.common.enums.UserTypeEnum;
import com.nt.facade.AdminFacade;
import com.nt.facade.AdminCommonFacade;
import com.nt.facade.SummaryFacade;
import com.nt.filter.AdminAuthRequired;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.*;
import com.nt.model.res.Holdem.HoldemTableRuleResVO;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.*;
import com.nt.utils.AdminServletUtils;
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

@Slf4j
@RestController
@RequestMapping("/api/admin")
@Api(value = "Admin相关接口", tags = "Admin")
public class AdminController {

    @Resource
    private AdminFacade adminFacade;

    @Resource
    private AdminCommonFacade adminCommonFacade;

    @Resource
    private SummaryFacade summaryFacade;

    @PostMapping("/createAgent")
    @ApiOperation(value = "创建agent")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public Boolean createAgent(@RequestBody CreateAgentRequestVO request) {
        return adminFacade.createAgent(request);
    }


    @PostMapping("/operatorList")
    @ApiOperation(value = "运营账号列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public PageResponseVO<AdminUserListResVO> operatorList(@RequestBody PageRequestVO<AdminUserListRequestVO> request) {
        return adminFacade.getOperatorList(request,UserTypeEnum.MANAGER_OPERATOR);
    }


    @PostMapping("/createOperator")
    @ApiOperation(value = "创建运营")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean createOperator(@RequestBody CreateSubAdminRequestVO request) {
        return adminFacade.createOperator(request);
    }

    @PostMapping("/updateOperatorStatus")
    @ApiOperation(value = "修改运营状态")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean updateOperatorStatus(@RequestBody AdminUserUpdateRequestVO request) {
        return adminFacade.updateOperatorStatus(request);
    }

    @PostMapping("/updateOperatorPassword")
    @ApiOperation(value = "修改运营密码")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean updateOperatorPassword(@RequestBody AdminUserUpdatePasswordRequestVO request) {
        return adminFacade.updateOperatorPassword(request,UserTypeEnum.MANAGER_OPERATOR);
    }

    @PostMapping("/updateAdminUserPassword")
    @ApiOperation(value = "修改个人密码")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public Boolean updateAdminUserPassword(@RequestBody AdminUserUpdatePasswordRequestVO request) {
        return adminFacade.updateAdminUserPassword(AdminServletUtils.getUserLogin(), request);
    }


    @PostMapping("/updateOperator")
    @ApiOperation(value = "运营账号编辑")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean updateOperator(@RequestBody AdminUserUpdateRequestVO request) {
        return adminFacade.updateOperator(request,UserTypeEnum.MANAGER_OPERATOR);
    }

    @PostMapping("/summary")
    @ApiOperation(value = "汇总")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public AdminSummaryResVO summary(@RequestBody AdminSummaryRequestVO request) {
        return summaryFacade.requestSummary(request);
    }


    @PostMapping("/member/list")
    @ApiOperation(value = "会员列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminMemberListResVO> memberList(@RequestBody PageRequestVO<AdminMemberListRequestVO> request) {
        return adminCommonFacade.getMemberList(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/member/balance/list")
    @ApiOperation(value = "会员余额详情列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminMemberBalanceListResVO> memberBalanceDetailList(@RequestBody PageRequestVO<AdminMemberBalanceListRequestVO> request) {
        return adminCommonFacade.getMemberBalanceDetailList(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/member/withdraw/list")
    @ApiOperation(value = "会员提现列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminMemberChainOrderResVO> memberWithdrawList(@RequestBody PageRequestVO<AdminMemberOrderChainListRequestVO> request) {
        return adminCommonFacade.getMemberOrderChainList(AdminServletUtils.getUserLogin(), request, OrderChainType.WITHDRAW_USDT.code());
    }

    @PostMapping("/member/charge/list")
    @ApiOperation(value = "会员充值列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminMemberChainOrderResVO> memberChargeList(@RequestBody PageRequestVO<AdminMemberOrderChainListRequestVO> request) {
        return adminCommonFacade.getMemberOrderChainList(AdminServletUtils.getUserLogin(), request, OrderChainType.CHARGE_USDT.code());
    }

    @PostMapping("/member/chainWallet/list")
    @ApiOperation(value = "会员链上钱包列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminChainUserWalletListResVO> memberChainWalletList(@RequestBody PageRequestVO<AdminChainUserWalletListRequestVO> request) {
        return adminCommonFacade.getMemberChainWalletList(AdminServletUtils.getUserLogin(), request);
    }


    @PostMapping("/agent/list")
    @ApiOperation(value = "代理商列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminAgentListResVO> agentList(@RequestBody PageRequestVO<AdminAgentListRequestVO> request) {
        return adminCommonFacade.getAgentList(request);
    }


    @PostMapping("/agent/update")
    @ApiOperation(value = "代理商编辑")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean updateAgent(@RequestBody AdminAgentUpdateVO request) {
        return adminCommonFacade.updateAgent(request);
    }

    @PostMapping("/agent/updateStatus")
    @ApiOperation(value = "代理商更改状态")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public Boolean updateAgentStatus(@RequestBody AdminAgentUpdateVO request) {
        return adminCommonFacade.updateAgentStatus(request);
    }

    @PostMapping("/agent/updateLoginPassword")
    @ApiOperation(value = "代理商修改密码")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER})
    public Boolean updateAgentPassword(@RequestBody AdminUserUpdatePasswordRequestVO request) {
        return adminCommonFacade.updateAgentPassword(request);
    }

    @PostMapping("/holdem/game/rule/create")
    @ApiOperation(value = "创建德州规则模板")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public Boolean createHoldemTableRuleTemplate(@RequestBody AdminHoldemTableRuleTemplateRequestVO request) {
        return adminFacade.createHoldemTableRuleTemplate(request);
    }

    @PostMapping("/holdem/game/rule/update")
    @ApiOperation(value = "更新德州规则模板 (状态更新也在这里)")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public Boolean updateHoldemTableRuleTemplate(@RequestBody AdminHoldemTableRuleTemplateRequestVO request) {
        return adminFacade.updateHoldemTableRuleTemplate(request);
    }

    @PostMapping("/holdem/game/rule/list")
    @ApiOperation(value = "德州规则模板列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminHoldemTableRuleTemplateListResVO> holdemTableRuleTemplateList(
            @RequestBody PageRequestVO<AdminHoldemTableRuleTemplateListRequestVO> request) {
        return adminCommonFacade.getHoldemTableRuleTemplateList(request);
    }

    @PostMapping("/table/list")
    @ApiOperation(value = "桌子列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminHoldemTableListResVO> holdemTableList(@RequestBody PageRequestVO<AdminHoldemTableListRequestVO> request) {
        return adminCommonFacade.getHoldemTableList(request);
    }

    @PostMapping("/holdem/game/list")
    @ApiOperation(value = "德州游戏列表 (已完成)")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AdminHoldemGameListResVO> holdemGameList(@RequestBody PageRequestVO<AdminGameListRequestVO> request) {
        return adminCommonFacade.getHoldemGameList(request);
    }

    @PostMapping("/holdem/game/player/list")
    @ApiOperation(value = "游戏玩家列表(已完成)")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public List<AdminHoldemGamePlayerListResVO> holdemGamePlayerList(@RequestBody AdminGameIdRequestVO request) {
        return adminCommonFacade.getHoldemGamePlayerList(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/setDirectDividendRate")
    @ApiOperation(value = "设置直推分成比例")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public void setDirectDividendRate(@RequestBody AdminDirectDividendRateRequestVO requestVO) {
        adminFacade.setDirectDividendRate(requestVO);
    }

    @PostMapping("/getDirectDividendRate")
    @ApiOperation(value = "获取直推分成比例")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public AdminDirectDividendRateResVO getDirectDividendRate() {
        return adminFacade.getDirectDividendRate();
    }
}
