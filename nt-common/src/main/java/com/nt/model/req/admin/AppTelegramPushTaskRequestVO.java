package com.nt.model.req.admin;

import com.nt.repository.telegram.domain.AppTelegramPushTaskDO;
import com.nt.repository.telegram.domain.AppTelegramPushTemplateDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AppTelegramPushTaskRequestVO", description = "推送任务请求实体")
public class AppTelegramPushTaskRequestVO extends AppTelegramPushTaskDO {

}
