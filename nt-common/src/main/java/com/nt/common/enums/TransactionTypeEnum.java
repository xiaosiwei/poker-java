package com.nt.common.enums;

import lombok.Getter;

/**
 * 链路类型枚举
 */
@Getter
public enum TransactionTypeEnum {

    UNKNOW(-1, TransactionCategoryTypeEnum.UNKNOW, "未知"),
    MINT(0, TransactionCategoryTypeEnum.MINT, "铭文铸造"),
    TRANS(1, TransactionCategoryTypeEnum.MINT, "铭文赠送"),
    MARKET(2, TransactionCategoryTypeEnum.MINT, "铭文市场交易"),

    USDT_WITHDRAW(3, TransactionCategoryTypeEnum.USDT, "USDT提现"),

    USDT_CHARGE(4, TransactionCategoryTypeEnum.USDT, "USDT充值"),

    MINT_CARD(5, TransactionCategoryTypeEnum.CARD, "卡牌铸造"),

    RAFFLE_ROUND(6, TransactionCategoryTypeEnum.RAFFLE_TICKET, "奖池开奖"),

    ;

    private Integer code;

    private TransactionCategoryTypeEnum categoryType;

    private String message;

    TransactionTypeEnum(Integer code, TransactionCategoryTypeEnum categoryType, String message) {
        this.code = code;
        this.message = message;
        this.categoryType = categoryType;
    }

    public Integer code() {
        return code;
    }
}
