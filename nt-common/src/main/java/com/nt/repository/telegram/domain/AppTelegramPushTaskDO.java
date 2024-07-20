package com.nt.repository.telegram.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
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
@TableName("nt_app_telegram_push_task")
public class AppTelegramPushTaskDO extends BaseDO {
    @ApiModelProperty("模板ID")
    private Long templateId;
    @ApiModelProperty("模板名称")
    private String templateName;
    @ApiModelProperty("任务状态: 0-关闭;1-等待中;2-推送中;3-已完成")
    private Integer status;
    @ApiModelProperty("任务时间")
    private LocalDateTime taskTime;
    @ApiModelProperty("触达人数")
    private Long touchUserCount;
    @ApiModelProperty("修改者/创建者名字")
    private String verifyUserName;
}
