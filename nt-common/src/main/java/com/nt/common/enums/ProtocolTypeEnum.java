package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum ProtocolTypeEnum {
    ERC(1, "以太坊钱包"),
    TRC(2, "波场钱包"),
    ;

    private final Integer code;
    private final String message;

    ProtocolTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ProtocolTypeEnum byCode(Integer code) {
        return Arrays.stream(ProtocolTypeEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
