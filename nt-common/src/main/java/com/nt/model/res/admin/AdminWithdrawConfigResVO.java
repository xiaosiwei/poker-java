package com.nt.model.res.admin;

import com.nt.repository.admin.domain.AdminWithdrawConfigDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminWithdrawConfigResVO", description = "提现配置信息")
public class AdminWithdrawConfigResVO extends AdminWithdrawConfigDO {

}
