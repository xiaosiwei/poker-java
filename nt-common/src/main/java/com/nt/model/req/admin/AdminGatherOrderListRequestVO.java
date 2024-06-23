package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminGatherOrderListRequestVO", description = "归集请求实体")
public class AdminGatherOrderListRequestVO extends AdminBaseRequestVO {
    @ApiModelProperty("协议类型")
    private Integer protocol;
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("变更时间 - 开始")
    private LocalDateTime startUpdateTime;
    @ApiModelProperty("变更时间 - 结束")
    private LocalDateTime endUpdateTime;
}
