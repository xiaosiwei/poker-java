package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum OrderChainStatusEnum {

    EXCEPTION(-10, "异常单"),

    WAIT_AUDIT(9, "待审核"),
    WAIT_SUBMIT(10, "待提交交易"),
    WAIT_CONFIRM(20, "待确认"),

    WAIT_PAY(21, "待支付"),

    SUCCESS(30, "成功"),
    FAIL(40, "失败"),
    ;

    private final Integer code;
    private final String message;

    OrderChainStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static OrderChainStatusEnum byCode(Integer code) {
        return Arrays.stream(OrderChainStatusEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
