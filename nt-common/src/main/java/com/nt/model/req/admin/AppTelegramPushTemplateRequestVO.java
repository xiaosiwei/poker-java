package com.nt.model.req.admin;

import com.nt.repository.telegram.domain.AppTelegramPushTemplateDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@ApiModel(value = "AppTelegramPushTemplateRequestVO", description = "推送模板请求实体")
public class AppTelegramPushTemplateRequestVO extends AppTelegramPushTemplateDO {

}
