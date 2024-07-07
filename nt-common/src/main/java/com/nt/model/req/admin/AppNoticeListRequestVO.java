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

    @ApiModelProperty("排序类型：0.权重 1.创建时间 2.修改时间 默认0")
    private Integer sortType=0;

    @ApiModelProperty("排序状态：0.倒序 1.正序")
    private Integer sortStatus=0;
}
