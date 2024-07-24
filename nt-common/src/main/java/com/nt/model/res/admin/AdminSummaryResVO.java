package com.nt.model.res.admin;

import com.nt.repository.admin.domain.AdminSummaryDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminSummaryResVO", description = "汇总信息")
public class AdminSummaryResVO extends AdminSummaryDO {
    @ApiModelProperty("推荐链接")
    private String referLink;
}
