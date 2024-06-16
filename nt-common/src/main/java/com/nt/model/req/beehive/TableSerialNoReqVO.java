package com.nt.model.req.beehive;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableSerialNoReqVO {

    @ApiModelProperty("桌子ID")
    private Long tableId;

}
