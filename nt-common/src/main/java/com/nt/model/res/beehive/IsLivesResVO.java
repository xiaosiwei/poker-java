package com.nt.model.res.beehive;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author tutu
 * @Date 2024/5/22
 **/
@Data
public class IsLivesResVO {

    @ApiModelProperty("连接情况")
    private List<LiveInfo> liveInfoList = new ArrayList<>();

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LiveInfo {
        private Boolean live;
        private Long userId;
    }

}
