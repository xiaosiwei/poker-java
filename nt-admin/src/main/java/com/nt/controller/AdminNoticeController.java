package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.common.filter.AuthRequired;
import com.nt.facade.AdminFacade;
import com.nt.facade.AdminNoticeFacade;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.AppNoticeListRequestVO;
import com.nt.model.req.admin.CreateAgentRequestVO;
import com.nt.model.req.admin.CreateSubAdminRequestVO;
import com.nt.model.req.admin.UpdateAppNoticeVO;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.AppNoticeResVO;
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
@RequestMapping("/api/admin/notice")
@Api(value = "Notice相关接口", tags = "Admin")
public class AdminNoticeController {

    @Resource
    private AdminNoticeFacade adminNoticeFacade;

    @PostMapping("/list")
    @ApiOperation(value = "notice列表")
    @AuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public PageResponseVO<AppNoticeResVO> announceList(@RequestBody PageRequestVO<AppNoticeListRequestVO> request) {
        return adminNoticeFacade.listNoticePage(request.getParam(), request.getPage(), request.getPageSize());
    }

    @PostMapping("/create")
    @ApiOperation(value = "创建Notice")
    @AuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public Boolean createNotice(@RequestBody UpdateAppNoticeVO request) {
        return adminNoticeFacade.createNotice(request);
    }


    @PostMapping("/update")
    @ApiOperation(value = "更新NOTICE")
    @AuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR})
    public Boolean updateNotice(@RequestBody UpdateAppNoticeVO request) {
        return adminNoticeFacade.updateNotice(request);
    }
}
