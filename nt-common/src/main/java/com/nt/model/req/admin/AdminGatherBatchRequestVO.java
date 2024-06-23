package com.nt.model.req.admin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@ApiModel(value = "AdminGatherBatchRequestVO", description = "批量归集请求实体")
public class AdminGatherBatchRequestVO {
    @ApiModelProperty("批量归集用户ID")
    private Long userId;
    @ApiModelProperty("协议")
    private Integer protocol;
}
