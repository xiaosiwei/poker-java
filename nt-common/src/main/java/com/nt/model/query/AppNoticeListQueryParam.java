package com.nt.model.query;

import com.nt.repository.wallet.domain.ChainChainOrderDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel(value = "AppNoticeListQueryParam", description = "公告列表请求参数")
public class AppNoticeListQueryParam {

    @ApiModelProperty("状态: 0-禁用;1-启用")
    private Integer status;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("排序类型：0.权重 1.创建时间 2.修改时间 默认0")
    private Integer sortType=0;

    @ApiModelProperty("排序状态：0.倒序 1.正序")
    private Integer sortStatus=0;
}
