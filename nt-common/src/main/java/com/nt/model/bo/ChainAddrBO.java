package com.nt.model.bo;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChainAddrBO {

    @ApiModelProperty("钱包地址")
    private String addr;

    @ApiModelProperty("钱包密码")
    private String password;

    @ApiModelProperty("钱包私钥")
    private String privateKey;

    @ApiModelProperty("钱包路径")
    private String walletDir;

}
