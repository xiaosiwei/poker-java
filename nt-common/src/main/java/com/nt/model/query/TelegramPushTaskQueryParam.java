package com.nt.model.query;

import com.nt.repository.telegram.domain.AppTelegramPushTaskDO;
import com.nt.repository.telegram.domain.AppTelegramPushTemplateDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;


@Data
@ApiModel(value = "TelegramPushTaskQueryParam", description = "数据库请求参数")
public class TelegramPushTaskQueryParam extends AppTelegramPushTaskDO {
}
