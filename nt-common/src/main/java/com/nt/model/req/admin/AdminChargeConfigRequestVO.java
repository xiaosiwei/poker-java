package com.nt.model.req.admin;

import com.nt.repository.admin.domain.AdminChargeConfigDO;
import com.nt.repository.admin.domain.AdminWithdrawConfigDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminChargeConfigRequestVO", description = "充值配置修改请求实体")
public class AdminChargeConfigRequestVO extends AdminChargeConfigDO {

}
