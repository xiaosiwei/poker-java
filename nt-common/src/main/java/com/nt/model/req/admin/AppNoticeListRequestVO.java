package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AppNoticeListRequestVO", description = "公告请求实体")
public class AppNoticeListRequestVO {
    @ApiModelProperty("状态: 0-禁用;1-启用")
    private Integer status;
    @ApiModelProperty("标题")
    private String title;
}
