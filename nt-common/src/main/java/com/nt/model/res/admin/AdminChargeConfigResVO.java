package com.nt.model.res.admin;

import com.nt.repository.admin.domain.AdminChargeConfigDO;
import com.nt.repository.admin.domain.AdminWithdrawConfigDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminChargeConfigResVO", description = "充值配置信息")
public class AdminChargeConfigResVO extends AdminChargeConfigDO {

}
