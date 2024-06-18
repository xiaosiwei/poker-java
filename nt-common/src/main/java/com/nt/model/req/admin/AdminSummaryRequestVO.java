package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminSummaryRequestVO", description = "汇总请求实体")
public class AdminSummaryRequestVO {
    private Long adminUserId;
    private Long userTelegramId;
    private LocalDate startDay;
    private LocalDate endDay;
}
