package com.nt.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.nt.common.enums.telegram.TelegramLanguageTypeEnum;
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
import com.nt.utils.TelegramDataValidator;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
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

    @Value("${project.env}")
    private String env;

    @PostMapping("/login/tg/{username}")
    @ApiOperation(value = "TG登录")
    public UserInfoVO loginByTgId(@PathVariable String username, @RequestBody JSONObject requestParam) throws Exception {
        log.info("TG LOGIN -> username={}, body={}", username, JSON.toJSONString(requestParam));
        AppTelegramBotDO botDO = telegramBotService.getByUsername(username);
        if (null == botDO) {
            throw new RuntimeException("bot not exist!!!");
        }
        if (env.equalsIgnoreCase("prod")) { //生产环境必须校验
            TelegramDataValidator.dataIsValid(botDO.getToken(), requestParam);
        } else if (!requestParam.containsKey("xingniu2024")) { // TODO: 15/7/2024 星牛测试专用通道
            TelegramDataValidator.dataIsValid(botDO.getToken(), requestParam);
        }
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
}
