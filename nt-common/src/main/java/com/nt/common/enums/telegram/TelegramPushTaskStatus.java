// All rights reserved
package com.nt.common.enums.telegram;


import com.nt.common.enums.IEnumItem;
import com.nt.utils.CompareUtils;

/**
 * @version 1.0
 * @created 2023/3/3 上午11:17
 **/
public enum TelegramPushTaskStatus implements IEnumItem<Integer, String> {
    CLOSE(0, "关闭"),
    WAITING(1, "等待中"),
    PUSHING(2, "推送中"),
    FINISH(3, "已完成"),
    ;

    /**
     * 异常编码
     */
    private Integer code;

    /**
     * 异常提示
     */
    private String message;

    TelegramPushTaskStatus(Integer code, String message) {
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