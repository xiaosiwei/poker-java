package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum IncrStatus {
    ERROR(-1, "错误"),
    INIT(0, "初始化"),
    NON(1, "无需买保险"),
    BUYING(2, "购买保险中"),
    DONE(3, "投保完成"),
    GIVE_UP(4, "放弃购买"),

    MATCHED(5, "买中保险"),

    NO_MATCHED(6, "未买中保险"),
    ;
    private Integer code;

    private String message;

    IncrStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static IncrStatus byCode(Integer code) {
        return Arrays.stream(IncrStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

}
