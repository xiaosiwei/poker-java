package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum HoldemPlayerAction {
    CHECK(0, "CHECK"),
    BET(1, "BET"),
    CALL(2, "CALL"),
    RAISE(3, "CALL"),
    FOLD(4, "FOLD"),
    ALL_IN(5, "ALL IN")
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
