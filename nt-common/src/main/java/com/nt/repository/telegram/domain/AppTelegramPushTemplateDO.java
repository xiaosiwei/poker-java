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
@TableName("nt_app_telegram_push_template")
public class AppTelegramPushTemplateDO extends BaseDO {
    @ApiModelProperty("模板名称")
    private String name;
    @ApiModelProperty("图片地址")
    private String photoUrl;
    @ApiModelProperty("内容")
    private String text;
    @ApiModelProperty("推送状态: 0-关闭;1-开启")
    private Integer status;
    @ApiModelProperty("任务创建次数")
    private Integer taskCount;
    @ApiModelProperty("修改者/创建者名字")
    private String verifyUserName;
}
