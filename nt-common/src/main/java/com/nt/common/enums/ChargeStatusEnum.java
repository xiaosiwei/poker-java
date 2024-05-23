package com.nt.common.enums;

/**
 * 链路类型枚举
 */
public enum ChargeStatusEnum {
    INIT(0, "待充值"),
    SUCCESS(1, "充值成功"),
    FAIL(2, "充值失败"),
    ;

    private Integer code;

    private String message;

    ChargeStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer code() {
        return code;
    }
}
