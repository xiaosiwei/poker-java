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
@TableName("nt_app_user_table_ext")
@ApiModel(value = "AppUserExtDO", description = "用户附加信息")
public class AppUserExtDO extends BaseDO {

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
