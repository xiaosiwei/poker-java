package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum WalletTypeEnum {

    USDT(1, "USDT"),
    COIN(2, "金币"),

    DIAMOND(3, "砖石"),
    ;

    private final Integer code;
    private final String message;

    WalletTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static WalletTypeEnum byCode(Integer code) {
        return Arrays.stream(WalletTypeEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
