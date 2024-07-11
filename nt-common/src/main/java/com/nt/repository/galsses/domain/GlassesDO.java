package com.nt.repository.galsses.domain;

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
@TableName("nt_glasses")
public class GlassesDO extends BaseDO {

    @ApiModelProperty("密钥")
    private String secret;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("过期时间")
    private LocalDateTime expireTime;

}
