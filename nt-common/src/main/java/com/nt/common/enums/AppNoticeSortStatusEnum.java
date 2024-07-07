package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum AppNoticeSortStatusEnum {
    ORDER_BY_DESC(0, "倒序"),

    ORDER_BY_ASC(1, "正序"),
    ;

    private final Integer code;
    private final String message;

    AppNoticeSortStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static AppNoticeSortStatusEnum byCode(Integer code) {
        return Arrays.stream(AppNoticeSortStatusEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}

