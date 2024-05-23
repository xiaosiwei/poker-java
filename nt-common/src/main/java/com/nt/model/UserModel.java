package com.nt.model;

import com.nt.repository.user.domain.AppUserDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "UserModel", description = "用户对象")
public class UserModel extends AppUserDO {
    // 签名相关
    @ApiModelProperty("签名所需nonce")
    private String nonce;
    @ApiModelProperty("钱包签名结果(需回传后端)")
    private String signature;
}
