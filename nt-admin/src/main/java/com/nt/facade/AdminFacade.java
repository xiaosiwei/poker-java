package com.nt.facade;

import com.nt.common.enums.SexType;
import com.nt.common.enums.UserStatusEnum;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.req.admin.CreateAgentRequestVO;
import com.nt.model.req.admin.CreateSubAdminRequestVO;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.user.AppUserRepository;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppTelegramBotService;
import com.nt.service.AppUserService;
import com.nt.utils.AdminServletUtils;
import com.nt.utils.AssertUtils;
import com.nt.utils.PasswordEncryptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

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

    @Transactional(rollbackFor = Throwable.class)
    public Boolean createAgent(CreateAgentRequestVO request) {
        AssertUtils.notNull(request.getTelegramUserid(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        loginLogoutFacade.validateUsernameDuplicate(request.getUserName());

        // 创建普通用户，用于记录钱包信息
        AppUserDO appUserDO = appUserService.createAdminUser(-1L, UserTypeEnum.AGENT, request.getTelegramUserid(), request.getName());

        // 创建agentUser信息
        AdminUserDO adminUserDO = new AdminUserDO();
        adminUserDO.setAppUserId(appUserDO.getId());
        adminUserDO.setUserName(request.getUserName());
        adminUserDO.setSalt(PasswordEncryptor.generateSalt());
        adminUserDO.setLoginPassword(PasswordEncryptor.hashPassword(request.getLoginPassword(), adminUserDO.getSalt()));
        adminUserDO.setStatus(UserStatusEnum.NORMAL.getCode());
        adminUserRepository.save(adminUserDO);

        // 创建tgbot相关信息
        AppTelegramBotDO botDO = appTelegramBotService.addBot(adminUserDO.getTelegramUserId(), appUserDO.getId(), request.getTgbotName(),
                request.getTgbotUserName(), request.getTgbotToken());
        return botDO != null;
    }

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

        return adminSubUserRepository.save(adminSubUserDO);
    }
}
