package com.nt.repository.telegram.domain;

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
@TableName("nt_app_telegram_bot")
public class AppTelegramBotDO extends BaseDO {

    @ApiModelProperty("所属用户ID")
    private Long userId;

    @ApiModelProperty("机器人名称")
    private String name;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("凭证")
    private String token;

    @ApiModelProperty("回调使用的Key")
    private String callbackKey;

    @ApiModelProperty("线程数")
    private Integer threadNum;

    @ApiModelProperty("状态：1=启用，0=禁用")
    private Integer status;
}
