package com.nt.facade;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.nt.common.enums.UserStatusEnum;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.*;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.AdminUserListResVO;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.game.HoldemTableRuleTemplateRepository;
import com.nt.repository.game.domain.holdem.HoldemTableRuleTemplateDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppTelegramBotService;
import com.nt.service.AppUserService;
import com.nt.utils.AdminServletUtils;
import com.nt.utils.AssertUtils;
import com.nt.utils.JacksonUtils;
import com.nt.utils.PasswordEncryptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
public class AdminFacade {
    @Resource
    private AppTelegramBotService appTelegramBotService;
    @Resource
    private AppUserService appUserService;
    @Resource
    private AdminUserRepository adminUserRepository;
    @Resource
    private AdminSubUserRepository adminSubUserRepository;
    @Resource
    private LoginLogoutFacade loginLogoutFacade;
    @Resource
    private HoldemTableRuleTemplateRepository holdemTableRuleTemplateRepository;

    @Transactional(rollbackFor = Throwable.class)
    public Boolean createAgent(CreateAgentRequestVO request) {
        AssertUtils.notNull(request.getTelegramUserId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        loginLogoutFacade.validateUsernameDuplicate(request.getUserName());

        // 创建普通用户，用于记录钱包信息
        AppUserDO appUserDO = appUserService.createAdminUser(-1L, UserTypeEnum.AGENT, request.getTelegramUserId(), request.getName());

        // 创建agentUser信息
        AdminUserDO adminUserDO = new AdminUserDO();
        adminUserDO.setAppUserId(appUserDO.getId());
        adminUserDO.setUserName(request.getUserName());
        adminUserDO.setSalt(PasswordEncryptor.generateSalt());
        adminUserDO.setLoginPassword(PasswordEncryptor.hashPassword(request.getLoginPassword(), adminUserDO.getSalt()));
        adminUserDO.setStatus(UserStatusEnum.NORMAL.getCode());
        adminUserDO.setUserType(UserTypeEnum.AGENT.getCode());
        adminUserDO.setDividendRate(request.getDividendRate());
        adminUserDO.setTelegramUserId(request.getTelegramUserId());

        adminUserDO.setName(request.getName());
        adminUserDO.setAdminUserId(-1L);
        adminUserRepository.save(adminUserDO);

        // 创建tgbot相关信息
        AppTelegramBotDO botDO = appTelegramBotService.addBot(adminUserDO.getId(), appUserDO.getId(), request.getTgbotName(),
                request.getTgbotUserName(), request.getTgbotToken());
        return botDO != null;
    }
    public PageResponseVO<AdminUserListResVO> getOperatorList(PageRequestVO<AdminUserListRequestVO> request){
        paramValidate(request);
        AdminUserListRequestVO param = request.getParam();
        IPage<AdminUserDO> adminUserDOPage = adminUserRepository.pageByParam(UserTypeEnum.MANAGER_OPERATOR,param.getUserName(),null
                 ,request.getPage(), request.getPageSize());
        List<AdminUserDO> adminUserDOList = adminUserDOPage.getRecords();

        List<AdminUserListResVO> resVOList = Lists.newArrayList();
        for (AdminUserDO adminUserDO : adminUserDOList) {
            AdminUserListResVO resVO = new AdminUserListResVO();
            BeanUtils.copyProperties(adminUserDO, resVO);
            resVOList.add(resVO);
        }
        PageResponseVO<AdminUserListResVO> result = new PageResponseVO<>();
        result.setTotal(adminUserDOPage.getTotal());
        result.setRecords(resVOList);
        return result;
    }

    public Boolean updateOperator(AdminUserUpdateRequestVO request){
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notBlank(request.getName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Name mustn't be blank!");
        return adminUserRepository.updateOperator(request.getId(),request.getName());
    }

    public boolean updateOperatorStatus(AdminUserUpdateRequestVO request){
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        return  adminUserRepository.updateStatus(request.getId(),request.getStatus()==0?1:0,request.getStatus());
    }

    public boolean updateAdminUserPassword(AdminTokenDTO tokenDTO, AdminUserUpdatePasswordRequestVO request){
        AssertUtils.notNull(request.getOldPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getNewPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        AdminUserDO adminUserDO=adminUserRepository.getByUserName(tokenDTO.getUserName());
        AssertUtils.notNull(adminUserDO, IResponseStatusMsg.APIEnum.PARAM_ERROR);

        String oldPassword=PasswordEncryptor.hashPassword(request.getOldPassword(), adminUserDO.getSalt());
        AssertUtils.equal(oldPassword,adminUserDO.getLoginPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Password error!");

        //覆盖旧盐值，修改密码
        String salt=PasswordEncryptor.generateSalt();
        return adminUserRepository.updateAdminUserPassword(request.getId(),salt,PasswordEncryptor.hashPassword(request.getNewPassword(), salt));
    }

    @Transactional(rollbackFor = Throwable.class)
    public Boolean createOperator(CreateSubAdminRequestVO request) {
        AssertUtils.notBlank(request.getName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Name mustn't be blank!");
        AssertUtils.notBlank(request.getUserName(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "Username mustn't be blank!");
        AssertUtils.notBlank(request.getLoginPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR, "LoginPassword mustn't be blank!");
        loginLogoutFacade.validateUsernameDuplicate(request.getUserName());

        AdminSubUserDO adminSubUserDO = new AdminSubUserDO();
        adminSubUserDO.setUserName(request.getUserName());
        adminSubUserDO.setSalt(PasswordEncryptor.generateSalt());
        adminSubUserDO.setLoginPassword(PasswordEncryptor.hashPassword(request.getLoginPassword(), adminSubUserDO.getSalt()));
        adminSubUserDO.setName(request.getName());
        adminSubUserDO.setAdminUserId(AdminServletUtils.getUserLogin().getAdminUserId());
        adminSubUserDO.setStatus(1);
        adminSubUserDO.setUserType(UserTypeEnum.MANAGER_OPERATOR.getCode());

        return adminSubUserRepository.save(adminSubUserDO);
    }

    public Boolean createHoldemTableRuleTemplate(AdminHoldemTableRuleTemplateRequestVO request) {
        AssertUtils.notNull(request.getMaxDividendAmount24(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notNull(request.getMaxDividendAmount58(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        HoldemTableRuleTemplateDO templateDO = new HoldemTableRuleTemplateDO();
        BeanUtils.copyProperties(request, templateDO);

        // 直接使用Map
        Map<Integer, BigDecimal> maxDividendMap = Maps.newHashMap();
        for (Integer i = 0;i < 2;i++) {
            maxDividendMap.put(i, BigDecimal.ZERO);
        }
        for (Integer i = 2;i <= 4;i++) {
            maxDividendMap.put(i, request.getMaxDividendAmount24());
        }
        for (Integer i = 5;i <= 8;i++) {
            maxDividendMap.put(i, request.getMaxDividendAmount58());
        }
        templateDO.setMaxDividendAmount(JacksonUtils.toJsonString(maxDividendMap));


        return holdemTableRuleTemplateRepository.save(templateDO);
    }

    public Boolean updateHoldemTableRuleTemplate(AdminHoldemTableRuleTemplateRequestVO request) {
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        HoldemTableRuleTemplateDO templateDO = new HoldemTableRuleTemplateDO();
        BeanUtils.copyProperties(request, templateDO);

        return holdemTableRuleTemplateRepository.updateById(templateDO);
    }
    private void paramValidate(PageRequestVO<?> request) {
        AssertUtils.isTrue(Objects.nonNull(request.getPage())
                && Objects.nonNull(request.getPageSize()), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.isTrue(request.getPageSize() <= 50, IResponseStatusMsg.APIEnum.PARAM_ERROR);
    }

}
