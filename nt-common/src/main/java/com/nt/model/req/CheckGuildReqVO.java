package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "CheckGuildReqVO", description = "公会校验对象")
public class CheckGuildReqVO {

    @ApiModelProperty(value = "公会名称")
    private String name;

    @ApiModelProperty(value = "公会编号")
    private String code;
}
