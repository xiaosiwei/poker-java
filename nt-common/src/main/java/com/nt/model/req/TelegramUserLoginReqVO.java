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

    private String query_id;

    private TgUser user;

    private String auth_date;

    private String hash;


    @Data
    public static class TgUser {
        @ApiModelProperty("telegram用户ID")
        private Long id;

        @ApiModelProperty("first name")
        private String first_name;

        @ApiModelProperty("last name")
        private String last_name;

        @ApiModelProperty("用户名")
        private String username;

        @ApiModelProperty("语言编码")
        private String language_code;

        @ApiModelProperty("语言编码")
        private Boolean allows_write_to_pm;

    }
}
