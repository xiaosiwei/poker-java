package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminAgentListRequestVO", description = "代理商列表请求实体")
public class AdminAgentListRequestVO{
    @ApiModelProperty("代理商账号")
    private String adminUserName;
    @ApiModelProperty("代理商昵称")
    private String name;
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
}
