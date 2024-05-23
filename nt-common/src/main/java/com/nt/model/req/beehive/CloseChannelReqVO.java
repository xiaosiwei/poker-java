package com.nt.model.req.beehive;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CloseChannelReqVO {

    @ApiModelProperty("目标用户ID")
    private List<Long> userIds;

}
