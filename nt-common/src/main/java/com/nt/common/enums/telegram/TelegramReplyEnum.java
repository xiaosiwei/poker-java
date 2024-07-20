package com.nt.common.enums.telegram;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum TelegramReplyEnum {
    REPLY_WALLET_IMPORT("1", "导入钱包回复"),
    REPLY_WALLET_WITHDRAW("2", "提现回复"),
    ;
    private final String code;
    private final String desc;

    TelegramReplyEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TelegramReplyEnum byCode(String code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(TelegramReplyEnum.values()).filter(enu -> enu.getCode().equals(code))
                .findFirst().orElse(null);
    }


}
