package com.nt.model.query;

import com.nt.repository.wallet.domain.AppOrderChainDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "AppOrderChainQueryParam", description = "数据库请求参数")
public class AppOrderChainQueryParam extends AppOrderChainDO {
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("更新时间 - 开始")
    private LocalDateTime startUpdateTime;
    @ApiModelProperty("更新时间 - 结束")
    private LocalDateTime endUpdateTime;
}
