package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;

import java.util.Arrays;

/**
 * 游戏类型枚举
 */
public enum RoomType {

    HOLDEM_NORMAL(1, "德州-拼桌"),
    HOLDEM_QUICK(2, "德州-快速"),
    ;

    private Integer code;

    // 人数限制

    private String message;

    RoomType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }

    public static RoomType byCode(Integer code) {
        return Arrays.stream(RoomType.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
