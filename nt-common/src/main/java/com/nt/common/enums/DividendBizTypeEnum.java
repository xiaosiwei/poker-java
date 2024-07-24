package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum DividendBizTypeEnum {
    GAME_HOLDEM(1, "游戏_德州"),
    ;

    private final Integer code;
    private final String message;

    DividendBizTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static DividendBizTypeEnum byCode(Integer code) {
        return Arrays.stream(DividendBizTypeEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
