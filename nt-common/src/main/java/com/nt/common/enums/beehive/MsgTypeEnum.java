package com.nt.common.enums.beehive;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum MsgTypeEnum {

    GAME_HOLDEM(1, "游戏消息-德州"),
    CHAT(2, "聊天消息"),
    GAME_13S(3, "游戏消息-13水"),
    ;

    private final Integer code;
    private final String message;

    MsgTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static MsgTypeEnum byCode(Integer code) {
        return Arrays.stream(MsgTypeEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
