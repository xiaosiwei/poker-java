package com.nt.model.res.admin;

import com.nt.repository.admin.domain.AppNoticeDO;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminNoticeResVO", description = "公告信息返回实体")
public class AppNoticeResVO extends AppNoticeDO {
    public AppNoticeResVO(AppNoticeDO noticeDO) {
        BeanUtils.copyProperties(noticeDO, this);
    }
}
