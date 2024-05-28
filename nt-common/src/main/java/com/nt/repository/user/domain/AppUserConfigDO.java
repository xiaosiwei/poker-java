package com.nt.repository.user.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_app_user_config")
public class AppUserConfigDO extends BaseDO {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("配置KEY")
    private String paramKey;

    @ApiModelProperty("配置值")
    private String paramValue;

}
