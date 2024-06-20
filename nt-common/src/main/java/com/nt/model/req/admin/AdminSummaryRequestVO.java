package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminSummaryRequestVO", description = "汇总请求实体")
public class AdminSummaryRequestVO extends AdminBaseRequestVO {
    @ApiModelProperty("用户电报ID")
    private Long userTelegramId;
    @ApiModelProperty("汇总开始日期")
    private LocalDate startDay;
    @ApiModelProperty("汇总结束日期")
    private LocalDate endDay;
}
