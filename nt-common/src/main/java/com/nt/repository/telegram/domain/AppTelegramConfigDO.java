package com.nt.repository.telegram.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.TelegramLanguageTypeEnum;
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
@TableName("cds_app_telegram_config")
public class AppTelegramConfigDO extends BaseDO {
    @ApiModelProperty("Telegram用户ID")
    private Long telegramUserId;
    /**
     * @see TelegramLanguageTypeEnum
     */
    @ApiModelProperty("当前语言")
    private Integer language;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("推荐用户ID")
    private Long referUserId;
}
