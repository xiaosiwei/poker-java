package com.nt.common.enums;

/**
 * 链路类型枚举
 */
public enum OpType {
    ADD(1, "新增"),
    SUB(-1, "扣减"),
    ;

    private Integer code;

    private String message;

    OpType(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer code() {
        return code;
    }
}
