package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum DividendLogStatus {
    INIT(0, "待处理"),

    DONE(1, "已处理"),

    ;

    private final Integer code;
    private final String message;

    DividendLogStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static DividendLogStatus byCode(Integer code) {
        return Arrays.stream(DividendLogStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
