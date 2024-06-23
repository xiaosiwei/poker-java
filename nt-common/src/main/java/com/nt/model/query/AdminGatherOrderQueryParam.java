package com.nt.model.query;

import com.nt.repository.admin.domain.AdminGatherOrderDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "AdminGatherOrderQueryParam", description = "数据库请求参数")
public class AdminGatherOrderQueryParam extends AdminGatherOrderDO {
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("变更时间 - 开始")
    private LocalDateTime startUpdateTime;
    @ApiModelProperty("变更时间 - 结束")
    private LocalDateTime endUpdateTime;
}
