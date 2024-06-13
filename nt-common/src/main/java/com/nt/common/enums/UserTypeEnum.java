package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;

/**
 * 链路类型枚举
 */
@Getter
public enum UserTypeEnum {
    NORMAL(0, "普通用户"),

    SYS_APP(1, "系统内其他应用"),

    AGENT(2, "代理"),
    AGENT_OPERATION(3, "代理运营"),

    MANAGER(4, "管理员"),
    MANAGER_OPERATION(5, "公司运营"),
    ;

    private final Integer code;
    private final String message;

    UserTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static UserTypeEnum byCode(Integer code) {
        return Arrays.stream(UserTypeEnum.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, getCode());
    }


    public Integer code() {
        return code;
    }
}
