package com.nt.facade;

import com.nt.common.cache.AdminAuthCache;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.dto.AdminTokenDTO;
import com.nt.model.req.admin.AdminLoginRequestVO;
import com.nt.model.res.admin.AdminInfoResVO;
import com.nt.repository.admin.AdminSubUserRepository;
import com.nt.repository.admin.AdminUserRepository;
import com.nt.repository.admin.domain.AdminSubUserDO;
import com.nt.repository.admin.domain.AdminUserDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.service.AppTelegramBotService;
import com.nt.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Objects;

@Slf4j
@Service
public class LoginLogoutFacade {
    @Resource
    private AdminUserRepository adminUserRepository;
    @Resource
    private AdminSubUserRepository adminSubUserRepository;
    @Resource
    private AdminAuthCache adminAuthCache;
    @Resource
    private AppTelegramBotService telegramBotService;

    @Transactional(rollbackFor = Throwable.class)
    public AdminInfoResVO login(AdminLoginRequestVO request) {
        AssertUtils.notBlank(request.getUserName(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AssertUtils.notBlank(request.getLoginPassword(), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        String salt = Strings.EMPTY;
        String encryptPassword = Strings.EMPTY;
        // 这里写得有点low，先这样
        // 先搜admin
        AdminUserDO adminUserDO = adminUserRepository.getByUserName(request.getUserName());
        if (Objects.nonNull(adminUserDO)) {
            salt = adminUserDO.getSalt();
            encryptPassword = adminUserDO.getLoginPassword();
        }

        // 再搜subAdmin
        AdminSubUserDO adminSubUserDO = adminSubUserRepository.getByUserName(request.getUserName());
        if (Objects.nonNull(adminSubUserDO)) {
            salt = adminSubUserDO.getSalt();
            encryptPassword = adminSubUserDO.getLoginPassword();
        }
        AssertUtils.isTrue(StringUtils.isNotBlank(salt) && StringUtils.isNotBlank(encryptPassword), IResponseStatusMsg.APIEnum.PARAM_ERROR);

        // 校验密码
        AssertUtils.isTrue(PasswordEncryptor.verifyPassword(request.getLoginPassword(), encryptPassword, salt),
                IResponseStatusMsg.APIEnum.ACCOUNT_AUTH_FAIL, "登录名/密码不正确，请重新尝试");

        AdminTokenDTO tokenDTO = new AdminTokenDTO();
        AdminInfoResVO result = new AdminInfoResVO();

        String token = RandomCodeUtils.genCode(32);
        if (Objects.nonNull(adminUserDO)) {
            BeanUtils.copyProperties(adminUserDO, tokenDTO);
            // 保持运营和代理的 tokenDTO都为一样的 adminUserId
            tokenDTO.setAdminUserId(adminUserDO.getId());
            BeanUtils.copyProperties(adminUserDO, result);
        } else {
            BeanUtils.copyProperties(adminSubUserDO, tokenDTO);
            BeanUtils.copyProperties(adminSubUserDO, result);
        }
        result.setToken(token);
        tokenDTO.setToken(token);
        adminAuthCache.put(token, tokenDTO);

        // 尝试清理过期的缓存
        AsyncUtils.execute(() -> adminAuthCache.clearExpireKey());

        return result;
    }

    /**
     * 因为两个表，所以暂时先在这里做校验
     * 两个表不能有相同登录账号
     * @param username
     */
    public void validateUsernameDuplicate(String username) {
        AdminUserDO adminUserDO = adminUserRepository.getByUserName(username);
        AssertUtils.isNull(adminUserDO, IResponseStatusMsg.APIEnum.SERVER_ERROR);
        AdminSubUserDO adminSubUserDO = adminSubUserRepository.getByUserName(username);
        AssertUtils.isNull(adminSubUserDO, IResponseStatusMsg.APIEnum.SERVER_ERROR);
    }

    public Boolean logout(String token) {
        adminAuthCache.remove(token);
        return true;
    }

    public AdminInfoResVO getMyInfo(AdminTokenDTO tokenDTO) {
        AdminInfoResVO result = new AdminInfoResVO();
        BeanUtils.copyProperties(tokenDTO, result);

        AppTelegramBotDO botDO = telegramBotService.getByAdminUserId(AdminServletUtils.getAdminUserId());
        if (Objects.nonNull(botDO)) {
            result.setReferLink("https://t.me/" + botDO.getUsername());
        }
        return result;
    }
}
