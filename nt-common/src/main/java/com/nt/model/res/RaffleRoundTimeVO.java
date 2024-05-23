package com.nt.model.res;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "RaffleRoundTimeVO", description = "开奖时间数据")
public class RaffleRoundTimeVO {
    private Long current;
    private Long nextRoundTime;
}
