package com.nt.repository.chain.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("nt_chain_gather_wallet")
public class ChainGatherWalletDO extends BaseDO {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("协议")
    private Integer protocol;

    @ApiModelProperty("地址")
    private String addr;

    @ApiModelProperty("私钥")
    private String privateKey;

    @ApiModelProperty("钱包密码")
    private String password;

    @ApiModelProperty("钱包目录")
    private String walletDir;

    @ApiModelProperty("当前钱包余额")
    private BigDecimal amount;

    @ApiModelProperty("钱包归集金额阈值（达到这个金额的钱包才会进行归集）")
    private BigDecimal gatherThreshold;

    @ApiModelProperty("是否自动归集（开启之后有账户达到指定金额则触发归集）：0=否，1=是")
    private Integer autoGather;

}
