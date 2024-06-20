package com.nt.model.req.admin;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminMemberBalanceListRequestVO", description = "余额列表请求实体")
public class AdminMemberBalanceListRequestVO extends AdminBaseRequestVO {
    @ApiModelProperty("用户电报ID")
    private Long telegramId;
    @ApiModelProperty("用户昵称")
    private String name;
    @ApiModelProperty("流水类型")
    private Integer bizType;
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
}
