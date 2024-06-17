package com.nt.facade;

import com.nt.common.enums.UserStatusEnum;
import com.nt.common.enums.UserTypeEnum;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.req.admin.CreateAgentRequestVO;
import com.nt.model.req.admin.CreateSubAdminRequestVO;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminSummaryDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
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
import java.time.LocalDateTime;

@Slf4j
@Service
public class AgentFacade {
    @Resource
    private AdminSubUserRepository adminSubUserRepository;
    @Resource
    private LoginLogoutFacade loginLogoutFacade;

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
