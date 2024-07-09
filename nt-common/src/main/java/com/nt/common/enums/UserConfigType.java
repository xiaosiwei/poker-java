package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum UserConfigType {
    DEF_USER_DIVIDEND_RATE(1, "用户默认分红比例"),

    CUSTOM_TG_ACCOUNT(2, "代理TG客服账号"),
    ;

    private final Integer code;
    private final String message;

    UserConfigType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static UserConfigType byCode(Integer code) {
        return Arrays.stream(UserConfigType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
