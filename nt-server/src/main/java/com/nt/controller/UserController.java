package com.nt.controller;

import com.alibaba.fastjson2.JSON;
import com.nt.common.enums.TelegramLanguageTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.UserFacade;
import com.nt.model.req.*;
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
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    public UserInfoVO loginByTgId(@PathVariable String username, HttpServletRequest request) throws Exception {


        StringBuilder buffer = new StringBuilder();
        String line;
        try {
            BufferedReader reader = request.getReader();
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
        } catch (IOException e) {
            log.error("读取数据异常", e);
        }

        String jsonData = buffer.toString();
        log.info("TG login -> data:{}", jsonData);

        TelegramUserLoginReqVO reqVO = JSON.parseObject(jsonData, TelegramUserLoginReqVO.class);

//        this.checkData(username, reqVO); //参数校验
        AppTelegramConfigDO telegramConfigDO = telegramService.getByTelegramUserId(reqVO.getId());
        userFacade.login(telegramConfigDO.getUserId(), reqVO.getPhoto_url());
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

    private void checkData(String username, TelegramUserLoginReqVO reqVO) throws Exception {
        String hash = reqVO.getHash();

        // Sort data by keys
        List<String> keys = new ArrayList<>();
        keys.add("username=" + reqVO.getUsername());
        keys.add("auth_date=" + reqVO.getAuth_date());
        keys.add("first_name=" + reqVO.getFirst_name());
        keys.add("last_name=" + reqVO.getLast_name());
        keys.add("id=" + reqVO.getId());
        keys.add("photo_url=" + reqVO.getPhoto_url());
        Collections.sort(keys);

        String dataCheckString = String.join("\n", keys);
        // Compute HMAC-SHA256 hash
        Mac hasher = Mac.getInstance("HmacSHA256");

        AppTelegramBotDO telegramBotDO = telegramBotService.getByUsername(username);

        if (null == telegramBotDO) {
            throw new IllegalArgumentException("invalid bot username !!!!");
        }

        hasher.init(new SecretKeySpec(telegramBotDO.getToken().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));

        byte[] hashBytes = hasher.doFinal(dataCheckString.getBytes(StandardCharsets.UTF_8));

        String desHash = bytesToHex(hashBytes);

        if (!hash.equals(desHash)) {
            throw new Exception("Data is NOT from Telegram");
        }
        // 超过10秒则认为已经失效
        if (System.currentTimeMillis() - Long.parseLong(reqVO.getAuth_date()) * 1000L > 10000) {
            throw new Exception("Data is outdated");
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }

}
