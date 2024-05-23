package com.nt.common.enums;

public enum InnerWalletStatus implements IEnumItem {
    UNUSED(0, "未使用"),
    USED(1, "已使用");
    private Integer code;
    private String message;

    InnerWalletStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
