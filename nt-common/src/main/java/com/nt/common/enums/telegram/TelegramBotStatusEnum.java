package com.nt.common.enums.telegram;

/**
 * 链路类型枚举
 */
public enum TelegramBotStatusEnum {
    DISABLE(0, "禁用"),
    ENABLE(1, "启用"),
    ;

    private final Integer code;

    private final String message;

    TelegramBotStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer code() {
        return code;
    }
}
