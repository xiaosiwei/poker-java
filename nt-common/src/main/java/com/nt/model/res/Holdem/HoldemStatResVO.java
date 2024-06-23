package com.nt.model.res.Holdem;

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
@ApiModel(value = "HoldemStatResVO", description = "德州统计")
public class HoldemStatResVO {

    @ApiModelProperty("数据统计-总计预览信息")
    private HoldemStatPreviewResVO previewResVO = new HoldemStatPreviewResVO();

    @ApiModelProperty("数据统计-战绩列表")
    private List<HoldemStatListResVO> listResVOS = new ArrayList<>();

}
