package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public enum TableAction {
    ENTER(1, "进入"),
    BUY_IN(2, "带入"),
    OFFLINE(3, "掉线"),
    PLAYER_ACTION(4, "游戏动作"),
    QUIT(9, "退出");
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
