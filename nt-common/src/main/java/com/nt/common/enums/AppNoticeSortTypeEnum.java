package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum AppNoticeSortTypeEnum {

    ORDER_BY_WEIGHT(0, "权重"),

    ORDER_BY_CREATE(1, "创建时间"),

    ORDER_BY_UPDATE(2, "修改时间"),

    ;

    private final Integer code;
    private final String message;

    AppNoticeSortTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static AppNoticeSortTypeEnum byCode(Integer code) {
        return Arrays.stream(AppNoticeSortTypeEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
