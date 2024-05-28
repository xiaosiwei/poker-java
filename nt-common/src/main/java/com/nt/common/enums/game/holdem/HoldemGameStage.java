package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum HoldemGameStage {
    PREFLOP(1, "翻牌前阶段"),
    FLOP(2, "翻牌阶段"),
    TURN(3, "转牌阶段"),
    RIVER(4, "河牌阶段"),
    SHOWHAND(5, "比牌阶段"),
    INSURANCE(6, "已投保完成"),
    ;
    private Integer code;

    private String message;

    HoldemGameStage(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static HoldemGameStage byCode(Integer code) {
        return Arrays.stream(HoldemGameStage.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public HoldemGameStage nextStage() {
        return byCode(this.ordinal() + 1);
    }
}
