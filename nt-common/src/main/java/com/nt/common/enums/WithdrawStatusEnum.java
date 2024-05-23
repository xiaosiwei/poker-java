package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum WithdrawStatusEnum {
    PROCESSING(0, "处理中"),
    SUCCESS(1, "成功"),
    FAIL(2, "失败"),
    ;

    private final Integer code;
    private final String message;

    WithdrawStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static WithdrawStatusEnum byCode(Integer code) {
        return Arrays.stream(WithdrawStatusEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
