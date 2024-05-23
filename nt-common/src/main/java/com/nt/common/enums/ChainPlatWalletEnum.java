package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum ChainPlatWalletEnum {
    A_PLATE_FEE(1, "平台手续费钱包(A)"),
    B_ELITE_X(2, "平台EliteX奖励钱包(B)"),
    C_RAFFLE(3, "RaffleTix奖励钱包(C)"),
    D_OTHER(4, "其他应用钱包(D)"),

    RAFFLE_OPEN(5, "Raffle开奖(E)"),
    ;

    private final Integer code;
    private final String message;

    ChainPlatWalletEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ChainPlatWalletEnum byCode(Integer code) {
        return Arrays.stream(ChainPlatWalletEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
