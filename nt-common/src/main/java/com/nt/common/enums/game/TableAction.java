package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum TableAction {
    ENTER(1, "进入-观战"),
    BUY_IN(2, "带入-坐下"),
    LEAVE(-1, "退出"),

    CHANGE_SEAT(4, "换座位"),

    STAND_UP(5, "站起-保位离桌"),

    SIT_DOWN(6, "坐下-进入位置"),

    GAME(3, "游戏动作");
    private Integer code;

    private String message;

    TableAction(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static TableAction byCode(Integer code) {
        return Arrays.stream(TableAction.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
