package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum PlayerActionStatus {
    NEW(1, "新建"),
    PROCESSED(2, "已处理"),
    NOTIFIED(3, "已通知"),
    SETTLED(4, "已结算");
    private Integer code;

    private String message;

    PlayerActionStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static PlayerActionStatus byCode(Integer code) {
        return Arrays.stream(PlayerActionStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
