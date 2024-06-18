package com.nt.model.res.admin;

import com.nt.repository.admin.domain.AdminSummaryDO;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "AdminSummaryResVO", description = "汇总信息")
public class AdminSummaryResVO extends AdminSummaryDO {

}
