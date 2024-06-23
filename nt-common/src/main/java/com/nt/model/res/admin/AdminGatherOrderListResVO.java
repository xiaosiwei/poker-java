package com.nt.model.res.admin;

import com.nt.model.req.admin.AdminBaseRequestVO;
import com.nt.repository.admin.domain.AdminGatherOrderDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminGatherOrderListResVO", description = "归集列表响应实体")
public class AdminGatherOrderListResVO extends AdminGatherOrderDO {
    @ApiModelProperty("用户电报ID")
    private Long userTelegramId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("代理名字")
    private String adminUserName;
    @ApiModelProperty("钱包余额")
    private BigDecimal balance;
}
