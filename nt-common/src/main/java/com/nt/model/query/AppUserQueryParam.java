package com.nt.model.query;

import com.nt.repository.user.domain.AppUserDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "AppUserQueryParam", description = "数据库请求参数")
public class AppUserQueryParam extends AppUserDO {
    @ApiModelProperty("推广码模糊搜索")
    private String likeReferCode;
    @ApiModelProperty("创建时间 - 开始")
    private LocalDateTime startCreateTime;
    @ApiModelProperty("创建时间 - 结束")
    private LocalDateTime endCreateTime;
    @ApiModelProperty("最后登录时间 - 开始")
    private LocalDateTime startLastLoginTime;
    @ApiModelProperty("最后登录时间 - 结束")
    private LocalDateTime endLastLoginTime;
}
