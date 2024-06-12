package com.nt.repository.manage.domain;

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
@TableName("nt_app_notice")
public class AppNoticeDO extends BaseDO {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("预览图")
    private String previewImg;

    @ApiModelProperty("内容")
    private String content;

    @ApiModelProperty("是否在首页展示:1=是，0=否")
    private Integer showHome;

    @ApiModelProperty("权重，越大越靠前")
    private Integer weight;

    @ApiModelProperty("状态：1=启用，0=禁用")
    private Integer status;

}
