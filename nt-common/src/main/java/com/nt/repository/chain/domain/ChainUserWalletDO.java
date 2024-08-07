package com.nt.repository.chain.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.nt.repository.base.BaseDO;
import io.swagger.annotations.ApiModel;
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
@TableName("nt_chain_user_wallet")
@ApiModel(value = "ChainUserWalletDO", description = "用户链上钱包信息")
public class ChainUserWalletDO extends BaseDO {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("协议")
    private Integer protocol;

    @ApiModelProperty("地址")
    private String addr;

    @ApiModelProperty("hex地址")
    private String hexAddr;

    @ApiModelProperty("私钥")
    private String privateKey;

    @ApiModelProperty("钱包密码")
    private String password;

    @ApiModelProperty("钱包目录")
    private String walletDir;

    @ApiModelProperty("当前钱包余额")
    private BigDecimal amount;

    @ApiModelProperty("手续费余额")
    private BigDecimal gasAmount;

    @ApiModelProperty("归集状态：0=未进行，1=归集中")
    private Integer gatherStatus;

    @ApiModelProperty("状态：0=未分配，1=已分配")
    private Integer status;

}
