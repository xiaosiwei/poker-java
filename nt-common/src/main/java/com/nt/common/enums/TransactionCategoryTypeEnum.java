package com.nt.common.enums;

/**
 * 链路类型枚举
 */
public enum TransactionCategoryTypeEnum {

    UNKNOW(-1, "未知"),
    MINT(0, "铭文"),
    USDT(1, "USDT交易"),
    CARD(2, "卡牌合约数据"),
    RAFFLE_TICKET(3, "奖池数据"),
    ;

    private Integer code;
    private String message;

    TransactionCategoryTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer code() {
        return code;
    }
}
