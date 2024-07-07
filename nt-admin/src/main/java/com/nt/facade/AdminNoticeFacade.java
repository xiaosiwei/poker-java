package com.nt.facade;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nt.common.exception.IResponseStatusMsg;
import com.nt.model.query.AppNoticeListQueryParam;
import com.nt.model.req.admin.AppNoticeListRequestVO;
import com.nt.model.req.admin.UpdateAppNoticeVO;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.AppNoticeResVO;
import com.nt.repository.admin.AppNoticeRepository;
import com.nt.repository.admin.domain.AppNoticeDO;
import com.nt.utils.AssertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AdminNoticeFacade {
    @Resource
    private AppNoticeRepository appNoticeRepository;

    public PageResponseVO<AppNoticeResVO> listNoticePage(AppNoticeListRequestVO requestVO, Integer page, Integer pageSize) {

        AppNoticeListQueryParam appNoticeListQueryParam=new AppNoticeListQueryParam();
        appNoticeListQueryParam.setTitle(requestVO.getTitle());
        appNoticeListQueryParam.setStatus(requestVO.getStatus());
        appNoticeListQueryParam.setSortType(requestVO.getSortType());
        appNoticeListQueryParam.setSortStatus(requestVO.getSortStatus());

        IPage<AppNoticeDO> noticePage = appNoticeRepository.pageByParam(appNoticeListQueryParam, page, pageSize);
        PageResponseVO<AppNoticeResVO> response = new PageResponseVO<>();
        response.setTotal(noticePage.getTotal());
        response.setRecords(CollectionUtils.isEmpty(noticePage.getRecords()) ? new ArrayList<>()
                : noticePage.getRecords().stream().map(AppNoticeResVO::new).collect(Collectors.toList()));
        return response;
    }

    public Boolean createNotice(UpdateAppNoticeVO request) {
        AppNoticeDO appNoticeDO = new AppNoticeDO();
        BeanUtils.copyProperties(request, appNoticeDO);
        appNoticeDO.setShowHome(0);
        appNoticeDO.setStatus(0);
        appNoticeDO.setWeight(Objects.nonNull(request.getWeight()) ? request.getWeight() : 0);
        appNoticeDO.setAdminUserId(-1L);
        return appNoticeRepository.save(appNoticeDO);
    }

    public Boolean updateNotice(UpdateAppNoticeVO request) {
        AssertUtils.notNull(request.getId(), IResponseStatusMsg.APIEnum.PARAM_ERROR);
        AppNoticeDO appNoticeDO = new AppNoticeDO();
        BeanUtils.copyProperties(request, appNoticeDO);
        return appNoticeRepository.updateById(appNoticeDO);
    }
}
