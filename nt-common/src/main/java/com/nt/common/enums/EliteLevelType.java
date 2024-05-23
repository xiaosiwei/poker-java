package com.nt.common.enums;

import com.nt.utils.CompareUtils;

/**
 * 链路类型枚举
 */
public enum EliteLevelType implements IEnumItem<Integer, String> {

    ELITE(1, "ELITE会员"),
    ELITE_X(2, "一级会员"),
    ;

    private Integer code;

    private String message;

    EliteLevelType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return null;
    }

    @Override
    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }
}
