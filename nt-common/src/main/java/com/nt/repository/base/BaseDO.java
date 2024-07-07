package com.nt.repository.base;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;


@Data
public class BaseDO {

    @TableId(value="id",type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty("所属管理用户ID")
    private Long adminUserId;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.UPDATE)
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    @JsonIgnore
    @TableLogic
    @ApiModelProperty(hidden = true)
    private Integer deleted;

    @ApiModelProperty("数据md5")
    @TableField(exist = false)
    private String dataMd5;

}
