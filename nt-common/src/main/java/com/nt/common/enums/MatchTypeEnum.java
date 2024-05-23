package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum MatchTypeEnum {
    NO(1, "不匹配"),
    YES(2, "匹配"),
    ;

    private final Integer code;
    private final String message;

    MatchTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static MatchTypeEnum byCode(Integer code) {
        return Arrays.stream(MatchTypeEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
