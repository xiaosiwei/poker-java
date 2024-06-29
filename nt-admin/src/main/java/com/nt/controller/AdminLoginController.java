package com.nt.controller;

import com.nt.facade.LoginLogoutFacade;
import com.nt.filter.AdminAuthRequired;
import com.nt.model.req.admin.AdminLoginRequestVO;
import com.nt.model.res.admin.AdminInfoResVO;
import com.nt.utils.AdminServletUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/api/loginLogout")
@Api(value = "登录相关接口", tags = "LoginLogout")
public class AdminLoginController {
    @Resource
    private LoginLogoutFacade loginLogoutFacade;

    @PostMapping("/login")
    @ApiOperation(value = "用户登录")
    public AdminInfoResVO login(@RequestBody AdminLoginRequestVO request) {
        return loginLogoutFacade.login(request);
    }

    @PostMapping("/logout")
    @ApiOperation(value = "用户退出")
    @AdminAuthRequired
    public Boolean logout() {
        return loginLogoutFacade.logout(AdminServletUtils.getToken());
    }

    @PostMapping("/info/mine")
    @ApiOperation(value = "获取自己的用户信息")
    @AdminAuthRequired
    public AdminInfoResVO myInfo() {
        return loginLogoutFacade.getMyInfo(AdminServletUtils.getUserLogin());
    }
}
