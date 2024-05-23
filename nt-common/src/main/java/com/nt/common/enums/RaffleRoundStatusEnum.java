package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum RaffleRoundStatusEnum {
    INIT(0, "开奖中"),
    COMPLETED(1, "开奖完成"),
    ;

    private final Integer code;
    private final String message;

    RaffleRoundStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static RaffleRoundStatusEnum byCode(Integer code) {
        return Arrays.stream(RaffleRoundStatusEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
