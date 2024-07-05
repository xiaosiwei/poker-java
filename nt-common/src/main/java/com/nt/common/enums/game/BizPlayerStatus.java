package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public enum BizPlayerStatus {
    GAMING(10, "游戏对局中"),
    ALL_IN(20, "ALL-IN"),
    FOLD(30, "已经弃牌"),
    ;
    private final Integer code;

    private final String message;

    BizPlayerStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static BizPlayerStatus byCode(Integer code) {
        return Arrays.stream(BizPlayerStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public static boolean isFinalByCode(Integer code) {
        return BizPlayerStatus.FOLD.equalByCode(code) || BizPlayerStatus.ALL_IN.equalByCode(code);
    }

}
