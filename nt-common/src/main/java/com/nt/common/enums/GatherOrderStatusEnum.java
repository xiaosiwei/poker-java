package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum GatherOrderStatusEnum {

    INIT(0, "初始化"),
    FEE_WAIT_SUBMIT(1, "待转入手续费"),

    TRX_WAIT_CONFIRM(2, "TRX交易待确认"),

    TRX_TRANS_SUCCESS(3, "TRX下发成功"),

    WAIT_SUBMIT_ENERGY(4, "待申请能量"),
    FEE_CONFIRM(10, "Gas/Energy待确认"),
    FEE_SUCCESS(20, "Gas/Energy交易成功"),
    WAIT_SUBMIT(21, "待提交交易"),
    WAIT_CONFIRM(30, "待确认"),
    SUCCESS(40, "交易成功"),
    FEE_EXCEPTION(-10, "手续费提交异常"),
    FEE_FAIL(-20, "手续费交易失败"),
    SUBMIT_EXCEPTION(-30, "交易提交异常"),
    FAIL(-40, "失败"),
    ;

    private final Integer code;
    private final String message;

    GatherOrderStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static GatherOrderStatusEnum byCode(Integer code) {
        return Arrays.stream(GatherOrderStatusEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
