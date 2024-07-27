package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum PlayerMarkStatus {
    STAND_UP(4, "标记为站起"),
    LEAVE(-1, "标记为已退出"),
    NORMAL(0, "正常"),
    ;
    private Integer code;

    private String message;

    PlayerMarkStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static PlayerMarkStatus byCode(Integer code) {
        return Arrays.stream(PlayerMarkStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

}
