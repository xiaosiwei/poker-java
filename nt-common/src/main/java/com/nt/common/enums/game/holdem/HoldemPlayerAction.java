package com.nt.common.enums.game.holdem;

import com.nt.utils.CompareUtils;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

@Getter
public enum HoldemPlayerAction {
    CHECK(0, "CHECK"),
    ANTE(1, "ANTE"),
    BET(2, "BET"),
    BET_SMALL_BLIND(3, "SMALL BLIND"),
    BET_BIG_BLIND(4, "BIG BLIND"),
    CALL(5, "CALL"),
    RAISE(6, "RAISE"),
    FOLD(7, "FOLD"),
    ALL_IN(8, "ALL IN"),

    GUN(9, "GUN AMT"),
    ;
    private Integer code;

    private String message;

    HoldemPlayerAction(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public boolean equalByCode(Integer code) {
        return CompareUtils.equals(code, this.getCode());
    }

    public static HoldemPlayerAction byCode(Integer code) {
        return Arrays.stream(HoldemPlayerAction.values()).filter(en -> en.code.equals(code))
                .findFirst().orElse(null);
    }

    public static List<HoldemPlayerAction> realBetList() {
        return Arrays.asList(ANTE, BET, BET_SMALL_BLIND, BET_BIG_BLIND, CALL, RAISE, ALL_IN);
    }

    /**
     * 前置行为
     */
    public Boolean isPreAct(){
        return HoldemPlayerAction.ANTE.equals(this) || HoldemPlayerAction.BET_SMALL_BLIND.equals(this)
                || HoldemPlayerAction.BET_BIG_BLIND.equals(this) || HoldemPlayerAction.GUN.equals(this);
    }

    /**
     * 最终行为，操作后无法参与剩余轮次
     */
    public Boolean isFinalAct(){
        return HoldemPlayerAction.ALL_IN.equals(this) || HoldemPlayerAction.FOLD.equals(this);
    }

    /**
     * 自定义投注金额
     */
    public Boolean isSelfDefAmtAct(){
        return HoldemPlayerAction.RAISE.equals(this);
    }
}
