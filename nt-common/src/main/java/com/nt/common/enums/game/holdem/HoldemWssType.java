package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum HoldemWssType {
    TABLE(10, "桌子动作消息"),
    GAME(20, "游戏对局消息"),
    STAGE(30, "轮次翻转消息"),
    CLOSE(40, "游戏结束消息"),
    ;
    private Integer code;

    private String message;

    HoldemWssType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static HoldemWssType byCode(Integer code) {
        return Arrays.stream(HoldemWssType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
