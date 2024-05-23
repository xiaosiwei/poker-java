package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum SmcRoundStatusEnum {
    //1=预售，2=进行中，3=已结束
    PRE_SALE(1, "预售"),
    RUNNING(2, "进行中"),
    COMPLETED(3, "已结束"),
    NEW(99, "新建"),
    ;

    private final Integer code;
    private final String message;

    SmcRoundStatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static SmcRoundStatusEnum byCode(Integer code) {
        return Arrays.stream(SmcRoundStatusEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
