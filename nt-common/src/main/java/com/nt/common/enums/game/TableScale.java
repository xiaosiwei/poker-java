package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum TableScale {
    MICRO(1, "微型局"),
    SMALL(2, "小型局"),
    MEDIUM(3, "中型局"),
    HIGH(4, "大型局"),;
    private Integer code;

    private String message;

    TableScale(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static TableScale byCode(Integer code) {
        return Arrays.stream(TableScale.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
