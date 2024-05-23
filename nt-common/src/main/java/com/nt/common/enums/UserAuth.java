// Copyright (C) 2023 Meituan
// All rights reserved
package com.nt.common.enums;


import com.nt.utils.CompareUtils;

/**
 * @author xiaosiwei
 * @version 1.0
 * @created 2023/3/3 上午11:17
 **/
public enum UserAuth implements IEnumItem<Integer, String> {
    ROOT(1, "管理员"),
    NORMAL(2, "普通用户"),
    ;

    /**
     * 异常编码
     */
    private Integer code;

    /**
     * 异常提示
     */
    private String message;

    UserAuth(Integer code, String message) {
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

    @Override
    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }
}