package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum LockType {
    INNER_ADDR(0, "INNER_ADDR"),
    ;

    private final Integer code;

    private final String prefix;

    LockType(Integer code, String prefix) {
        this.code = code;
        this.prefix = prefix;
    }

    public static LockType byCode(Integer code) {
        return Arrays.stream(LockType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
