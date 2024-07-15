package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum AppConfigType {
    ERC_USDT_ADDR(1, "ERC20 USDT 合约地址"),

    TRC_USDT_ADDR(2, "TRC20 USDT 合约地址"),

    DIRECT_DIVIDEND_RATE(3, "会员直推比例"),

    RATE_USDT_2_COIN(4, "USDT换金币比例"),

    RATE_COIN_2_USDT(5, "金币换USDT比例"),
    ;

    private final Integer code;
    private final String message;

    AppConfigType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static AppConfigType byCode(Integer code) {
        return Arrays.stream(AppConfigType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
