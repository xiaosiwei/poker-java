package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum GatherStatusEnum {

    NONE(0, "未进行"),
    PROCESSING(1, "进行中"),
    ;

    private final Integer code;
    private final String message;

    GatherStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static GatherStatusEnum byCode(Integer code) {
        return Arrays.stream(GatherStatusEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
