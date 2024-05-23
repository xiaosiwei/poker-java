package com.nt.model.bo;

import com.nt.common.enums.WalletBizTypeEnum;
import com.nt.common.enums.WalletTypeEnum;
import lombok.Data;

import java.math.BigDecimal;


@Data
public class ActivityRedeemExtRuleBO extends BaseActivityExtRuleBO {

    private WalletTypeEnum walletType;

    private BigDecimal amount;

    private WalletBizTypeEnum bizType;

    private Integer codeNum;

    private Integer limitPerCode;

}
