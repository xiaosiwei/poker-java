package com.nt.common.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum WalletBizTypeEnum {
    USDT_CHARGE(5, OpType.ADD, "Charge USDT"),

    USDT_2_COIN_4_U(6, OpType.SUB, "USDT兑换金币"),

    USDT_2_COIN_4_C(7, OpType.ADD, "USDT兑换金币"),

    COIN_2_USDT_4_U(8, OpType.ADD, "金币兑换USDT"),

    COIN_2_USDT_4_C(9, OpType.SUB, "金币兑换USDT"),

    WITHDRAW(10, OpType.SUB, "提现"),

    WITHDRAW_FAIL(11, OpType.ADD, "提现失败"),

    GIVE_COIN(13, OpType.SUB, "赠送金币"),

    RECV_COIN(14, OpType.ADD, "收到赠予"),

    BUY_IN(15, OpType.SUB, "带入"),

    HOLDEM_SETTLEMENT(16, OpType.ADD, "德州结算"),

    DIVIDEND(17, OpType.ADD, "分成"),
    ;

    private final Integer code;

    private final OpType opType;
    private final String message;

    WalletBizTypeEnum(Integer code, OpType opType, String message) {
        this.code = code;
        this.opType = opType;
        this.message = message;
    }

    public static WalletBizTypeEnum byCode(Integer code) {
        return Arrays.stream(WalletBizTypeEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public Integer code() {
        return code;
    }
}
