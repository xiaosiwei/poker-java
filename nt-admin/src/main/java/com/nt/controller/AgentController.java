package com.nt.controller;

import com.nt.common.enums.OrderChainType;
import com.nt.common.enums.UserTypeEnum;
import com.nt.facade.AdminCommonFacade;
import com.nt.facade.AdminFacade;
import com.nt.facade.AgentFacade;
import com.nt.facade.SummaryFacade;
import com.nt.filter.AdminAuthRequired;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.*;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.*;
import com.nt.utils.AdminServletUtils;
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
@RequestMapping("/api/agent")
@Api(value = "Agent相关接口", tags = "Agent")
public class AgentController {
    @Resource
    private AgentFacade agentFacade;

    @Resource
    private AdminFacade adminFacade;

    @Resource
    private SummaryFacade summaryFacade;
    @Resource
    private AdminCommonFacade adminCommonFacade;

    @PostMapping("/createOperator")
    @ApiOperation(value = "创建运营")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public Boolean createOperator(@RequestBody CreateSubAdminRequestVO request) {
        return agentFacade.createOperator(request);
    }

    @PostMapping("/operatorList")
    @ApiOperation(value = "运营账号列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public PageResponseVO<AdminUserListResVO> operatorList(@RequestBody PageRequestVO<AdminUserListRequestVO> request) {
        return adminFacade.getOperatorList(request,UserTypeEnum.AGENT_OPERATOR);
    }

    @PostMapping("/updateOperatorStatus")
    @ApiOperation(value = "修改运营状态")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public Boolean updateOperatorStatus(@RequestBody AdminUserUpdateRequestVO request) {
        return adminFacade.updateOperatorStatus(request);
    }

    @PostMapping("/updateOperatorPassword")
    @ApiOperation(value = "修改运营密码")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public Boolean updateOperatorPassword(@RequestBody AdminUserUpdatePasswordRequestVO request) {
        return adminFacade.updateOperatorPassword(request,UserTypeEnum.AGENT_OPERATOR);
    }

    @PostMapping("/updateAdminUserPassword")
    @ApiOperation(value = "修改代理后台个人密码")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean updateAdminUserPassword(@RequestBody AdminUserUpdatePasswordRequestVO request) {
        return agentFacade.updateAgentPassword(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/updateOperator")
    @ApiOperation(value = "运营账号编辑")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public Boolean updateOperator(@RequestBody AdminUserUpdateRequestVO request) {
        return adminFacade.updateOperator(request,UserTypeEnum.AGENT_OPERATOR);
    }

    @PostMapping("/summary")
    @ApiOperation(value = "汇总")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public AdminSummaryResVO summary(@RequestBody AdminSummaryRequestVO request) {
        return summaryFacade.requestSummary(request);
    }

    @PostMapping("/member/list")
    @ApiOperation(value = "会员列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AdminMemberListResVO> memberList(@RequestBody PageRequestVO<AdminMemberListRequestVO> request) {
        return adminCommonFacade.getMemberList(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/member/switchStatus")
    @ApiOperation(value = "启用禁用会员")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean switchMemberStatus(@RequestBody AdminMemberListRequestVO request) {
        return agentFacade.switchMemberStatus(AdminServletUtils.getUserLogin(), request.getUserId());
    }

    @PostMapping("/member/balance/list")
    @ApiOperation(value = "会员余额详情列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AdminMemberBalanceListResVO> memberBalanceDetailList(@RequestBody PageRequestVO<AdminMemberBalanceListRequestVO> request) {
        return adminCommonFacade.getMemberBalanceDetailList(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/member/withdraw/list")
    @ApiOperation(value = "会员提现列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AdminMemberChainOrderResVO> memberWithdrawList(@RequestBody PageRequestVO<AdminMemberOrderChainListRequestVO> request) {
        return adminCommonFacade.getMemberOrderChainList(AdminServletUtils.getUserLogin(), request, OrderChainType.WITHDRAW_USDT.code());
    }

    @PostMapping("/member/charge/list")
    @ApiOperation(value = "会员充值列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AdminMemberChainOrderResVO> memberChargeList(@RequestBody PageRequestVO<AdminMemberOrderChainListRequestVO> request) {
        return adminCommonFacade.getMemberOrderChainList(AdminServletUtils.getUserLogin(), request, OrderChainType.CHARGE_USDT.code());
    }

    @PostMapping("/member/chainWallet/list")
    @ApiOperation(value = "会员链上钱包列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public PageResponseVO<AdminChainUserWalletListResVO> memberChainWalletList(@RequestBody PageRequestVO<AdminChainUserWalletListRequestVO> request) {
        return adminCommonFacade.getMemberChainWalletList(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/member/chainWallet/gather/list")
    @ApiOperation(value = "会员链上钱包归集记录列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public PageResponseVO<AdminGatherOrderListResVO> memberGatherOrderList(@RequestBody PageRequestVO<AdminGatherOrderListRequestVO> request) {
        return adminCommonFacade.getMemberGatherOrderList(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/member/chainWallet/gather/config/detail")
    @ApiOperation(value = "会员链上钱包归集配置详情")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public List<AdminGatherConfigResVO> gatherConfigDetail() {
        return agentFacade.gatherConfigDetail(AdminServletUtils.getUserLogin());
    }

    @PostMapping("/member/chainWallet/gather/config/update")
    @ApiOperation(value = "会员链上钱包归集配置更新")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public Boolean gatherConfigUpdate(@RequestBody List<AdminGatherConfigRequestVO> request) {
        return agentFacade.updateGatherConfig(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/member/chainWallet/gather/batchGather")
    @ApiOperation(value = "批量归集")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public Boolean batchGather(@RequestBody List<AdminGatherBatchRequestVO> request) {
        return agentFacade.batchGather(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/withdraw/config/update")
    @ApiOperation(value = "代理提现配置修改 / 新增")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public Boolean updateWithdrawConfig(@RequestBody AdminWithdrawConfigRequestVO request) {
        return agentFacade.updateWithdrawConfig(request);
    }

    @PostMapping("/withdraw/config/detail")
    @ApiOperation(value = "代理提现配置详情")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public AdminWithdrawConfigResVO withdrawConfigDetail() {
        AdminTokenDTO tokenDTO = AdminServletUtils.getUserLogin();
        Long adminUserId = UserTypeEnum.AGENT.equalByCode(tokenDTO.getUserType()) ? tokenDTO.getId() : tokenDTO.getAdminUserId();
        return agentFacade.getWithdrawConfigDetail(adminUserId);
    }

    @PostMapping("/charge/config/update")
    @ApiOperation(value = "代理充值配置修改 / 新增")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public Boolean updateChargeConfig(@RequestBody AdminChargeConfigRequestVO request) {
        return agentFacade.updateChargeConfig(request);
    }

    @PostMapping("/charge/config/detail")
    @ApiOperation(value = "代理充值配置详情")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public AdminChargeConfigResVO chargeConfigDetail() {
        AdminTokenDTO tokenDTO = AdminServletUtils.getUserLogin();
        Long adminUserId = UserTypeEnum.AGENT.equalByCode(tokenDTO.getUserType()) ? tokenDTO.getId() : tokenDTO.getAdminUserId();
        return agentFacade.getChargeConfigDetail(adminUserId);
    }

    @PostMapping("/holdem/game/rule/holdem/list")
    @ApiOperation(value = "德州规则模板列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AdminHoldemTableRuleTemplateListResVO> holdemTableRuleTemplateList(
            @RequestBody PageRequestVO<AdminHoldemTableRuleTemplateListRequestVO> request) {
        return adminCommonFacade.getHoldemTableRuleTemplateList(request);
    }

    @PostMapping("/holdem/table/create")
    @ApiOperation(value = "创建游戏桌子")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean createHoldemTable(@RequestBody AdminHoldemTableRequestVO request) {
        return agentFacade.createHoldemTable(request);
    }

    @PostMapping("/holdem/table/list")
    @ApiOperation(value = "桌子列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AdminHoldemTableListResVO>  holdemTableList(@RequestBody PageRequestVO<AdminHoldemTableListRequestVO> request) {
        return adminCommonFacade.getHoldemTableList(request);
    }

    @PostMapping("/table/update")
    @ApiOperation(value = "更新桌子")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean updateTable(@RequestBody AdminHoldemTableListRequestVO request) {
        return adminCommonFacade.updateTable(request);
    }

    @PostMapping("/holdem/game/list")
    @ApiOperation(value = "德州游戏列表 (已完成)")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AdminHoldemGameListResVO> holdemGameList(@RequestBody PageRequestVO<AdminGameListRequestVO> request) {
        return adminCommonFacade.getHoldemGameList(request);
    }

    @PostMapping("/holdem/game/detail")
    @ApiOperation(value = "游戏详情(已完成)")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public AdminHoldemGameDetailResVO holdemGameDetail(@RequestBody AdminGameIdRequestVO request) {
        return adminCommonFacade.getHoldemGameDetail(AdminServletUtils.getUserLogin(), request);
    }

    @PostMapping("/setCustomConfig")
    @ApiOperation(value = "代理客服配置")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public void setCustomConfig(@RequestBody AdminCustomRequestVO requestVO) {
        agentFacade.setCustomConfig(AdminServletUtils.getAdminUserId(), requestVO);
    }

    @PostMapping("/getCustomConfig")
    @ApiOperation(value = "获取代理客服配置信息")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT})
    public AdminCustomResVO getCustomConfig() {
        return agentFacade.getCustomConfig(AdminServletUtils.getAdminUserId());
    }

    @PostMapping("/push/template/list")
    @ApiOperation(value = "推送模板列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AppTelegramPushTemplateResVO> telegramPushTemplateList(@RequestBody PageRequestVO<AppTelegramPushTemplateRequestVO> request) {
        request.getParam().setAdminUserId(AdminServletUtils.getAdminUserId());
        return agentFacade.listPushTemplate(request);
    }

    @PostMapping("/push/template/create")
    @ApiOperation(value = "创建推送模板")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean telegramPushTemplateCreate(@RequestBody AppTelegramPushTemplateRequestVO request) {
        request.setAdminUserId(AdminServletUtils.getAdminUserId());
        return agentFacade.createPushTemplate(request);
    }

    @PostMapping("/push/template/status/switch")
    @ApiOperation(value = "改变推送模板状态 - 只传ID即可")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean telegramPushTemplateStatusSwitch(@RequestBody AppTelegramPushTemplateRequestVO request) {
        request.setAdminUserId(AdminServletUtils.getAdminUserId());
        return agentFacade.switchPushTemplateStatus(request);
    }

    @PostMapping("/push/template/status/delete")
    @ApiOperation(value = "删除推送模板 - 只传ID即可")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean telegramPushTemplateDelete(@RequestBody AppTelegramPushTemplateRequestVO request) {
        request.setAdminUserId(AdminServletUtils.getAdminUserId());
        return agentFacade.deletePushTemplate(request);
    }

    @PostMapping("/push/task/create")
    @ApiOperation(value = "创建推送任务")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean telegramPushTaskCreate(@RequestBody AppTelegramPushTaskRequestVO request) {
        request.setAdminUserId(AdminServletUtils.getAdminUserId());
        return agentFacade.createPushTask(request);
    }

    @PostMapping("/push/task/list")
    @ApiOperation(value = "推送任务列表")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public PageResponseVO<AppTelegramPushTaskResVO> telegramPushTaskList(@RequestBody PageRequestVO<AppTelegramPushTaskRequestVO> request) {
        request.getParam().setAdminUserId(AdminServletUtils.getAdminUserId());
        return agentFacade.listPushTask(request);
    }

    @PostMapping("/push/task/close")
    @ApiOperation(value = "关闭推送任务 - 只传ID即可")
    @AdminAuthRequired(userTypes = {UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public Boolean telegramPushTaskClose(@RequestBody AppTelegramPushTaskRequestVO request) {
        request.setAdminUserId(AdminServletUtils.getAdminUserId());
        return agentFacade.closeTelegramPushTask(request);
    }
}
