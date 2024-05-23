package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum SmcSpFromType {
    FROM_USDT(1, "USDT购买"),
    FROM_DIGIT(2, "DIGIT购买"),
    ;

    private final Integer code;
    private final String message;

    SmcSpFromType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static SmcSpFromType byCode(Integer code) {
        return Arrays.stream(SmcSpFromType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
