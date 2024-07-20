package com.nt.model.res.admin;

import com.nt.repository.telegram.domain.AppTelegramPushTaskDO;
import com.nt.repository.telegram.domain.AppTelegramPushTemplateDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

@Data
@NoArgsConstructor
@ApiModel(value = "AppTelegramPushTaskResVO", description = "推送任务返回实体")
public class AppTelegramPushTaskResVO extends AppTelegramPushTaskDO {
    @ApiModelProperty("图片地址")
    private String picUrl;
    @ApiModelProperty("内容")
    private String text;
}
