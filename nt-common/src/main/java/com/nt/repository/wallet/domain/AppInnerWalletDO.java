package com.nt.repository.wallet.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.common.enums.InnerWalletStatus;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("cds_app_inner_wallet")
public class AppInnerWalletDO extends BaseDO {
    @ApiModelProperty("地址")
    private String addr;
    @ApiModelProperty("目录密码")
    private String password;
    @ApiModelProperty("密钥: 存时加密，获取时解密")
    private String privateKey;
    @ApiModelProperty("目录")
    private String walletDir;
    /**
     * @see InnerWalletStatus
     */
    @ApiModelProperty("状态")
    private Integer status;
}
