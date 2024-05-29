package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum HoldemPlayerAction {
    CHECK(0, "CHECK"),
    ANTE(1, "ANTE"),
    BET(2, "BET"),
    BET_SMALL_BLIND(3, "SMALL BLIND"),
    BET_BIG_BLIND(4, "BIG BLIND"),
    CALL(5, "CALL"),
    RAISE(6, "RAISE"),
    FOLD(7, "FOLD"),
    ALL_IN(8, "ALL IN"),

    BUY_INSUR(9, "BUY INSURANCE")
    ;
    private Integer code;

    private String message;

    HoldemPlayerAction(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static HoldemPlayerAction byCode(Integer code) {
        return Arrays.stream(HoldemPlayerAction.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
