package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

@Getter
public enum HoldemRoomStatus {
    CLOSE(0, "房间关闭"),
    OPEN(1, "房间开启，暂无游戏"),
    RUNNING(2, "房间正在进行游戏")
    ;
    private Integer code;

    private String message;

    HoldemRoomStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static HoldemRoomStatus byCode(Integer code) {
        return Arrays.stream(HoldemRoomStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }
}
