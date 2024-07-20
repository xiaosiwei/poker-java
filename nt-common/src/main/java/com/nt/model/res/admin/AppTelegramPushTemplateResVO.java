package com.nt.model.res.admin;

import com.nt.repository.telegram.domain.AppTelegramPushTemplateDO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

@Data
@NoArgsConstructor
@ApiModel(value = "AppTelegramPushTemplateResVO", description = "推送信息返回实体")
public class AppTelegramPushTemplateResVO extends AppTelegramPushTemplateDO {
    public AppTelegramPushTemplateResVO(AppTelegramPushTemplateDO pushDO) {
        BeanUtils.copyProperties(pushDO, this);
    }
}
