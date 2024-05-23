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
@ApiModel(value = "ChangeLanguageReqVO", description = "修改系统语言信息")
public class ChangeLanguageReqVO {

    @ApiModelProperty("语言：1=中文，2=英文")
    private Integer language;
}
