package com.nt.model.req.game;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "QuickReadyReqVO", description = "快速场就绪请求")
public class QuickReadyReqVO {
    @ApiModelProperty("加入桌子用的KEY")
    private String queueKey;

}
