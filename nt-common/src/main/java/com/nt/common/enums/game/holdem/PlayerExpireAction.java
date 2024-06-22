package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum PlayerExpireAction {

    FOLD(7, "弃牌"),
    NO_INCR(8, "放弃保险"),
    ;
    private final Integer code;

    private final String message;

    PlayerExpireAction(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static PlayerExpireAction byCode(Integer code) {
        return Arrays.stream(PlayerExpireAction.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
