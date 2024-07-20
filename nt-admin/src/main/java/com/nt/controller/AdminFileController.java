package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.facade.AdminNoticeFacade;
import com.nt.filter.AdminAuthRequired;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.AppNoticeListRequestVO;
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
@RequestMapping("/api/admin/file")
@Api(value = "Notice相关接口", tags = "Admin")
public class AdminFileController {

}
