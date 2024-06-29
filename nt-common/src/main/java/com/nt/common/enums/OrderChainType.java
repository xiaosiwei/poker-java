package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum OrderChainType {
    CHARGE_USDT(1, "充值USDT"),

    WITHDRAW_USDT(2, "提现USDT"),

    GATHER_USDT_FEE(3, "归集USDT-手续费"),

    GATHER_USDT(4, "归集USDT-归集"),

    GATHER_USDT_ENERGY(5, "归集USDT-能量"),
    ;

    private final Integer code;
    private final String message;

    OrderChainType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static OrderChainType byCode(Integer code) {
        return Arrays.stream(OrderChainType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
