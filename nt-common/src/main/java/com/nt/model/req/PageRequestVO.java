package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@ApiModel(value = "PageRequestVO", description = "分页请求统一参数")
public class PageRequestVO<T> {

    @ApiModelProperty("页码")
    private Integer page;

    @ApiModelProperty("每页数据量")
    private Integer pageSize;

    @ApiModelProperty("其他筛选条件")
    private T param;

}
