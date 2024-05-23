package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum ChainEventType {
    ERC_USDT_TRANS(2, "Transfer", "ERC USDT转账"),
    TRC_USDT_TRANS(3, "Transfer", "TRC USDT转账"),
    ;

    private final Integer code;

    private final String event;
    private final String message;

    ChainEventType(Integer code,String event, String message) {
        this.code = code;
        this.message = message;
        this.event = event;
    }

    public static ChainEventType byCode(Integer code) {
        return Arrays.stream(ChainEventType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public static ChainEventType byEvent(String event) {
        return Arrays.stream(ChainEventType.values()).filter(en -> en.getEvent().equals(event))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
