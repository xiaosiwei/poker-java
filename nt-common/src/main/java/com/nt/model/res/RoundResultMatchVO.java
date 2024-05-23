package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "RoundResultMatchVO", description = "开奖匹配结果")
public class RoundResultMatchVO {

    @ApiModelProperty("号码")
    private Character code;

    @ApiModelProperty("匹配类型：1=不匹配，2=匹配")
    private Integer matchType;

}
