package com.nt.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.nt.common.enums.TelegramLanguageTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.UserFacade;
import com.nt.model.req.ChangeLanguageReqVO;
import com.nt.model.req.ChangePayPwdReqVO;
import com.nt.model.req.ChangeSexReqVO;
import com.nt.model.req.SetPayPwdReqVO;
import com.nt.model.res.UserInfoVO;
import com.nt.model.res.admin.AdminCustomResVO;
import com.nt.repository.admin.domain.AppNoticeDO;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.repository.telegram.domain.AppTelegramConfigDO;
import com.nt.repository.user.domain.AppUserDO;
import com.nt.service.AppTelegramBotService;
import com.nt.service.AppTelegramService;
import com.nt.utils.ServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Slf4j
@RestController
@RequestMapping("/api/user")
@Api(value = "用户相关接口", tags = "User")
public class UserController {

    @Resource
    private AppTelegramBotService telegramBotService;

    @Resource
    private AppTelegramService telegramService;

    @Resource
    private UserFacade userFacade;

    @PostMapping("/login/tg/{username}")
    @ApiOperation(value = "TG登录")
    public UserInfoVO loginByTgId(@PathVariable String username, @RequestBody JSONObject requestParam) throws Exception {
        log.info("TG LOGIN -> username={}, body={}", username, JSON.toJSONString(requestParam));
        AppTelegramBotDO botDO = telegramBotService.getByUsername(username);
        if (null == botDO) {
            throw new RuntimeException("bot not exist!!!");
        }
//        this.checkTelegramAuthorization(botDO.getToken(), requestParam);
        AppTelegramConfigDO telegramConfigDO = telegramService.getByTelegramUserId(requestParam.getJSONObject("user").getLong("id"));
        userFacade.login(telegramConfigDO.getUserId(), "");
        return this.currentInfo();
    }

    @PostMapping("/current/info")
    @ApiOperation(value = "获取当前用户信息")
    @AuthRequired
    public UserInfoVO currentInfo() {
        AppUserDO userDO = ServletUtils.getUserLogin();
        //密码、私钥不返回
        userDO.setPayPassword(null);
        userDO.setLoginPassword(null);
        UserInfoVO infoVO = new UserInfoVO();
        BeanUtils.copyProperties(userDO, infoVO);
        AppTelegramConfigDO telegramConfigDO = telegramService.getByTelegramUserId(userDO.getTelegramUserId());
        infoVO.setLanguage(telegramConfigDO == null ? TelegramLanguageTypeEnum.CHINESE.getCode() : telegramConfigDO.getLanguage());
        AppTelegramBotDO botDO = telegramBotService.getByAdminUserId(userDO.getAdminUserId());
        infoVO.setReferLink("https://t.me/" + botDO.getUsername() + "?start=" + userDO.getReferCode());
        infoVO.setBotUsername(botDO.getUsername());
        return infoVO;
    }

    @PostMapping("/change/language")
    @ApiOperation(value = "修改系统语言")
    @AuthRequired
    public void changeLanguage(@RequestBody ChangeLanguageReqVO reqVO) {
        userFacade.changeLanguage(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/change/sex")
    @ApiOperation(value = "修改性别")
    @AuthRequired
    public void changeSex(@RequestBody ChangeSexReqVO reqVO) {
        userFacade.changeSex(ServletUtils.getUserLogin(), reqVO.getSex());
    }

    @PostMapping("/change/payPwd")
    @ApiOperation(value = "修改支付密码")
    @AuthRequired
    public void changePayPwd(@RequestBody ChangePayPwdReqVO reqVO) {
        userFacade.changePayPwd(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/set/payPwd")
    @ApiOperation(value = "设置支付密码")
    @AuthRequired
    public void setPayPwd(@RequestBody SetPayPwdReqVO reqVO) {
        userFacade.setPayPwd(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/check/payPwd")
    @ApiOperation(value = "校验支付密码")
    @AuthRequired
    public Boolean checkPayPwd(@RequestBody SetPayPwdReqVO reqVO) {
        return userFacade.checkPayPwd(ServletUtils.getUserLogin(), reqVO);
    }

    @PostMapping("/is/set/payPwd")
    @ApiOperation(value = "是否设置支付密码")
    @AuthRequired
    public Boolean isSetPayPwd() {
        return userFacade.isSetPayPwd(ServletUtils.getUserLogin());
    }

    @PostMapping("/noticeList")
    @ApiOperation(value = "获取公告列表")
    @AuthRequired
    public List<AppNoticeDO> noticeList() {
        return userFacade.noticeList(ServletUtils.getUserLogin());
    }

    @PostMapping("/customConf")
    @ApiOperation(value = "获取客服配置信息")
    @AuthRequired
    public AdminCustomResVO customConf() {
        return userFacade.getCustomTgAccount(ServletUtils.getUserLogin());
    }

    public void checkTelegramAuthorization(String botToken, Map<String, String> authData) throws Exception {
        String checkHash = authData.get("hash");
        authData.remove("hash");

        List<String> dataCheckArr = new ArrayList<>();
        for (Map.Entry<String, String> entry : authData.entrySet()) {
            dataCheckArr.add(entry.getKey() + "=" + entry.getValue());
        }
        Collections.sort(dataCheckArr);
        String dataCheckString = String.join("\n", dataCheckArr);

        String secretKey = generateSecretKey(botToken);
        String hash = calculateHmacSHA256(secretKey, dataCheckString);

        if (!hash.equals(checkHash)) {
            throw new RuntimeException("Data is NOT from Telegram");
        }

        long authDate = Long.parseLong(authData.get("auth_date"));
        if (Instant.now().getEpochSecond() - authDate > 86400) {
            throw new RuntimeException("Data is outdated");
        }
    }

    private String generateSecretKey(String botToken) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] key = digest.digest(botToken.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(key);
    }

    private String calculateHmacSHA256(String secretKey, String data) throws Exception {
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256Hmac.init(secretKeySpec);
        byte[] hashBytes = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hashBytes);
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hashString = new StringBuilder();
        for (byte b : bytes) {
            hashString.append(String.format("%02x", b));
        }
        return hashString.toString();
    }

}
