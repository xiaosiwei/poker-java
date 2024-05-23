package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum GameStatus {
    CLOSE(0, "游戏结束"),
    RUNNING(1, "游戏进行"),
    DIVIDED(2, "已抽水"),
    ;
    private Integer code;

    private String message;

    GameStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static GameStatus byCode(Integer code) {
        return Arrays.stream(GameStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
