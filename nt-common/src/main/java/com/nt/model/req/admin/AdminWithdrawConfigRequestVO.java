package com.nt.model.req.admin;

import com.nt.repository.admin.domain.AdminWithdrawConfigDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminWithdrawConfigRequestVO", description = "提现配置修改请求实体")
public class AdminWithdrawConfigRequestVO extends AdminWithdrawConfigDO {

}
