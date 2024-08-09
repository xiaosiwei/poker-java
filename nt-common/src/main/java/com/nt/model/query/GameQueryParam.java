package com.nt.model.query;

import com.nt.repository.game.domain.GameDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel(value = "GameQueryParam", description = "数据库请求参数")
public class GameQueryParam extends GameDO {
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("最后更新时间 - 开始")
    private LocalDateTime startUpdateTime;
    @ApiModelProperty("最后更新时间 - 结束")
    private LocalDateTime endUpdateTime;
    @ApiModelProperty("桌ID列表")
    private List<Long> tableIds;
}
