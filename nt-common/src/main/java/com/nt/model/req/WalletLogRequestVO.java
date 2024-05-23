package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/2/18
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "WalletLogRequestVO", description = "钱包日志列表查询参数")
public class WalletLogRequestVO {

    @ApiModelProperty("钱包类型：1=USDT,2=金币,3=钻石")
    private Integer walletType;

    @ApiModelProperty("业务类型：5=充值USDT, 10=提现")
    private Integer bizType;

}
