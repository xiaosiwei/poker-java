package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum HoldemTableType {
    // Loose-Aggressive Game (松浪局)
    LAG_DOLLAR(1, "松浪局"),
    // Hyper-Aggressive Game (暴击局)
    HAG_DOLLAR(2, "暴击局"),
    // Turbo Game (快速局)
    TURBO_DOLLAR(3, "快速局"),
    // Classic (经典局)
    CLASSIC_DOLLAR(4,  "经典局"),
    ;

    private Integer code;
    private String message;

    HoldemTableType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static HoldemTableType byCode(Integer code) {
        return Arrays.stream(HoldemTableType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
