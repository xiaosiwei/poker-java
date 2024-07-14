package com.nt.model.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author tutu
 * @Date 2024/5/20
 **/
@Data
@NoArgsConstructor
@ApiModel(value = "TelegramUserLoginReqVO", description = "用户登录请求")
public class TelegramUserLoginReqVO {

    @ApiModelProperty("telegram用户ID")
    private Long id;

    @ApiModelProperty("first name")
    private String first_name;

    @ApiModelProperty("last name")
    private String last_name;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("头像")
    private String photo_url;

    @ApiModelProperty("授权时间")
    private String auth_date;

    @ApiModelProperty("hash")
    private String hash;
}
