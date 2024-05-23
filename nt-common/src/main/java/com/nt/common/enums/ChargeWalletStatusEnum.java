package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum ChargeWalletStatusEnum {
    READY(0, "准备就绪"),
    BUSY(1, "使用中"),
    RELEASING(3, "释放中"),
    ;

    private final Integer code;

    private final String prefix;

    ChargeWalletStatusEnum(Integer code, String prefix) {
        this.code = code;
        this.prefix = prefix;
    }

    public static ChargeWalletStatusEnum byCode(Integer code) {
        return Arrays.stream(ChargeWalletStatusEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
