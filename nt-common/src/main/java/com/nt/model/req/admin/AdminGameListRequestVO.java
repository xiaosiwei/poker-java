package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminGameListRequestVO", description = "游戏记录列表请求实体")
public class AdminGameListRequestVO extends AdminBaseRequestVO {
    @ApiModelProperty("场次ID")
    private Long id;
    @ApiModelProperty("桌子ID")
    private Long tableId;
    @ApiModelProperty("精确搜索房号")
    private Integer tableNo;
    @ApiModelProperty("钱包类型")
    private Integer walletType;
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("最后登录时间 - 开始")
    private LocalDateTime startUpdateTime;
    @ApiModelProperty("最后登录时间 - 结束")
    private LocalDateTime endUpdateTime;
}
