package com.nt.model.res;

import com.nt.repository.user.domain.AppUserDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "UserInfoVO", description = "用户信息详情")
public class UserInfoVO extends AppUserDO {

    @ApiModelProperty("语言：1=中文，2=英文")
    private Integer language;

    @ApiModelProperty("推荐链接")
    private String referLink;

    @ApiModelProperty("代理bot")
    private String botUsername;
}
