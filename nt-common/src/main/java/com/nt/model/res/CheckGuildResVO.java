package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "CheckGuildReqVO", description = "公会校验响应")
public class CheckGuildResVO {

    @ApiModelProperty(value = "公会名称是否被占用")
    private boolean nameIsExist = false;

    @ApiModelProperty(value = "公会编号是否被占用")
    private boolean codeIsExist = false;
}
