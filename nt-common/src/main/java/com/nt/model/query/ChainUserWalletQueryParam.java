package com.nt.model.query;

import com.nt.repository.chain.domain.ChainUserWalletDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel(value = "ChainUserWalletQueryParam", description = "数据库请求参数")
public class ChainUserWalletQueryParam extends ChainUserWalletDO {
    @ApiModelProperty("最小USDT余额")
    private BigDecimal minAmount;

    @ApiModelProperty("最大USDT余额")
    private BigDecimal maxAmount;
    @ApiModelProperty("更新时间 - 开始")
    private LocalDateTime startUpdateTime;
    @ApiModelProperty("更新时间 - 结束")
    private LocalDateTime endUpdateTime;
    @ApiModelProperty("用户ID列表")
    private List<Long> userIds;
}
