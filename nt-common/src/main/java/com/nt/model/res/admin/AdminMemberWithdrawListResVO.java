package com.nt.model.res.admin;

import com.nt.repository.wallet.domain.AppOrderChainDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminMemberWithdrawListResVO", description = "用户提现列表返回实体")
public class AdminMemberWithdrawListResVO extends AppOrderChainDO {
    @ApiModelProperty("代理商名称")
    private String adminUserName;
    @ApiModelProperty("用户电报ID")
    private Long telegramId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("累计充值")
    private BigDecimal totalChargeAmount;
    @ApiModelProperty("累计提现")
    private BigDecimal totalWithdrawAmount;
}
