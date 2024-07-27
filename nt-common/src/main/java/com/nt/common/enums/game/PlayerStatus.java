package com.nt.common.enums.game;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.RecursiveTask;

@Getter
public enum PlayerStatus {
    VIEW(1, "观战"),
    SIT_DOWN(2, "坐下，还未开始"),
    ONLINE(3, "正常游戏中"),

    STAND_UP(4, "保位离桌"),
    LEAVE(-1, "已退出");
    private Integer code;

    private String message;

    PlayerStatus(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static PlayerStatus byCode(Integer code) {
        return Arrays.stream(PlayerStatus.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    // 表示正在桌上的状态
    public static List<Integer> statusCodeOnTable() {
        List<Integer> res = new ArrayList<>();
        res.add(SIT_DOWN.code);
        res.add(ONLINE.code);
        res.add(STAND_UP.code);
        return res;
    }

    public static List<Integer> statusCodeOnline() {
        List<Integer> result = statusCodeOnTable();
        result.add(VIEW.code);
        return result;
    }
}
