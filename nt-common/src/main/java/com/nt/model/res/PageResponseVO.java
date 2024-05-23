package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "PageResponseVO", description = "分页请求统一响应参数")
public class PageResponseVO<T> {

    @ApiModelProperty("总数据量")
    private Long total = 0L;

    @ApiModelProperty("数据列表")
    private List<T> records = new ArrayList<>();

}
