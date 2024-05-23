package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "ChangeSexReqVO", description = "修改性别信息")
public class ChangeSexReqVO {

    @ApiModelProperty("语言：1=男，2=女")
    private Integer sex;
}
