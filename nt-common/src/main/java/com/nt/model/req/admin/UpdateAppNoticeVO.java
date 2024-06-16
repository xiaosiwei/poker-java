package com.nt.model.req.admin;

import com.nt.repository.admin.domain.AppNoticeDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "UpdateAppNoticeVO", description = "公告更新请求实体 (创建通用)")
public class UpdateAppNoticeVO extends AppNoticeDO {

}
