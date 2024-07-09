package com.nt.repository.user.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_risk_player_info")
@ApiModel(value = "RiskPlayerInfoDO", description = "风控-玩家信息")
public class RiskPlayerInfoDO extends BaseDO {

    @ApiModelProperty("所属用户ID")
    private Long userId;

    @ApiModelProperty("玩家ID")
    private Long playerId;

    @ApiModelProperty("精度")
    private double lat;

    @ApiModelProperty("纬度")
    private double lon;

    @ApiModelProperty("IP地址")
    private String ip;

    @ApiModelProperty("设备码")
    private String device;

    @ApiModelProperty("最后登录时间")
    private LocalDateTime lastLoginTime;
}
