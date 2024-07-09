package com.nt.facade;

import com.nt.common.cache.AuthCache;
import com.nt.common.enums.UserConfigType;
import com.nt.common.enums.UserStatusEnum;
import com.nt.common.exception.APIRuntimeException;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.common.filter.AuthInterceptor;
import com.nt.model.req.ChangeLanguageReqVO;
import com.nt.model.req.ChangePayPwdReqVO;
import com.nt.model.req.SetPayPwdReqVO;
import com.nt.model.res.admin.AdminCustomResVO;
import com.nt.repository.admin.AppNoticeRepository;
import com.nt.repository.admin.domain.AppNoticeDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppTelegramService;
import com.nt.service.AppUserConfigService;
import com.nt.service.AppUserService;
import com.nt.utils.AsyncUtils;
import com.nt.utils.PasswordEncryptor;
import com.nt.utils.RandomCodeUtils;
import com.nt.utils.ServletUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Component
@Slf4j
public class UserFacade {

    @Resource
    private AppUserService userService;

    @Resource
    private AuthCache authCache;

    @Resource
    private AppTelegramService telegramService;

    @Resource
    private AppNoticeRepository appNoticeRepository;

    @Resource
    private AppUserConfigService userConfigService;

    public String login(Long userId, String photoUrl) {

        AppUserDO userDO = userService.getById(userId);

        if (!UserStatusEnum.NORMAL.equalByCode(userDO.getStatus())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.USER_DISABLE);
        }

        if (StringUtils.isBlank(userDO.getAvatar()) && StringUtils.isNotBlank(photoUrl)) {
            AppUserDO update = new AppUserDO();
            update.setId(userDO.getId());
            update.setAvatar(photoUrl);
            userService.updateById(update);
            userDO.setAvatar(photoUrl);
        }
        String token = RandomCodeUtils.genCode(32);
        userDO.setToken(token);
        authCache.put(token, userDO);
        ServletUtils.setUserLogin(userDO);
        // 尝试清理过期的缓存
        AsyncUtils.execute(() -> authCache.clearExpireKey());
        return token;
    }

    public void changeSex(AppUserDO userDO, Integer sex) {
        //更新性别
        AppUserDO update = new AppUserDO();
        update.setId(userDO.getId());
        update.setSex(sex);
        userService.updateById(update);
        //更新缓存
        userDO.setSex(sex);
        authCache.put(userDO.getToken(), userDO);
    }

    public void changeLanguage(AppUserDO userLogin, ChangeLanguageReqVO reqVO) {
        telegramService.switchLanguage(userLogin.getTelegramUserId(), reqVO.getLanguage());
    }

    public void changePayPwd(AppUserDO userLogin, ChangePayPwdReqVO reqVO) {
        AppUserDO userDO = userService.getById(userLogin.getId());
        if (!PasswordEncryptor.verifyPassword(reqVO.getPrePayPwd(), userDO.getPayPassword(), userDO.getSalt())) {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.ERROR_PAY_PWD);
        }
        AppUserDO update = new AppUserDO();
        update.setId(userDO.getId());
        update.setPayPassword(PasswordEncryptor.hashPassword(reqVO.getCurPayPwd(), userDO.getSalt()));
        userService.updateById(update);
    }

    public void setPayPwd(AppUserDO userLogin, SetPayPwdReqVO reqVO) {
        AppUserDO userDO = userService.getById(userLogin.getId());
        if (StringUtils.isBlank(reqVO.getCurPayPwd())) {
            userDO.setPayPassword(PasswordEncryptor.hashPassword(reqVO.getCurPayPwd(), userDO.getSalt()));
        } else {
            throw new APIRuntimeException(IResponseStatusMsg.APIEnum.ALREADY_SET_PAY_PWD);
        }
    }

    public Boolean isSetPayPwd(AppUserDO userLogin) {
        AppUserDO userDO = userService.getById(userLogin.getId());
        return StringUtils.isNotBlank(userDO.getPayPassword());
    }

    public Boolean checkPayPwd(AppUserDO userLogin, SetPayPwdReqVO reqVO) {
        AppUserDO userDO = userService.getById(userLogin.getId());
        return PasswordEncryptor.verifyPassword(reqVO.getCurPayPwd(), userDO.getPayPassword(), userDO.getSalt());
    }

    public List<AppNoticeDO> noticeList(AppUserDO userLogin) {
        return appNoticeRepository.listAllEnable();
    }

    public AdminCustomResVO getCustomTgAccount(AppUserDO userLogin) {
        String res = userConfigService.getString(userLogin.getAdminUserId(), UserConfigType.CUSTOM_TG_ACCOUNT);
        AdminCustomResVO resVO = new AdminCustomResVO();
        resVO.setTgAccount(res);
        return resVO;
    }
}
