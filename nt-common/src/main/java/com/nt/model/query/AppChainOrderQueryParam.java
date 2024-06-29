package com.nt.model.query;

import com.nt.repository.wallet.domain.ChainChainOrderDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel(value = "AppChainOrderQueryParam", description = "数据库请求参数")
public class AppChainOrderQueryParam extends ChainChainOrderDO {
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("更新时间 - 开始")
    private LocalDateTime startUpdateTime;
    @ApiModelProperty("更新时间 - 结束")
    private LocalDateTime endUpdateTime;
    @ApiModelProperty("用户ID列表")
    private List<Long> userIds;
}
