package com.nt.common.enums;

import com.nt.utils.CompareUtils;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@AllArgsConstructor
@NoArgsConstructor
public enum SmcScoreRule {
    LEVEL_1(1, "1位匹配", 1L),
    LEVEL_2(2, "2位匹配", 5L),
    LEVEL_3(3, "3位匹配", 30L),
    LEVEL_4(4, "4位匹配", 200L),
    LEVEL_5(5, "5位匹配", 1000L),
    LEVEL_6(6, "6位匹配", 10000L),
    ;

    /**
     * 异常编码
     */
    private Integer level;

    /**
     * 异常提示
     */
    private String message;

    /**
     * 奖励基础金额
     */
    private Long score;

    public Integer getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public Long getScore() {
        return score;
    }

    public static SmcScoreRule getByLevel(Integer level) {
        return Arrays.stream(SmcScoreRule.values())
                .filter(o -> o.getLevel().equals(level)).findFirst().orElse(null);
    }

    public static SmcScoreRule getLevel(String source, String des){
        int level = 0;
        for (int i = 0; i < 6; i++) {
            if (source.charAt(i) == des.charAt(i)) {
                level ++;
            }
        }
        return getByLevel(level);
    }

    public boolean equalByLevel(Integer level) {
        return CompareUtils.equals(level, getLevel());
    }
}
