package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminGameIdRequestVO", description = "游戏ID请求实体")
public class AdminGameIdRequestVO {
    @ApiModelProperty("请求的游戏ID")
    private Long gameId;
}
