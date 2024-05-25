package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum TableStatus {
    CLOSE(0, "桌子关闭"),
    OPEN(1, "桌子开启，暂无游戏"),
    RUNNING(2, "桌子 正在进行游戏")
    ;
    private Integer code;

    private String message;

    TableStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static TableStatus byCode(Integer code) {
        return Arrays.stream(TableStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
