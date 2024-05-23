// Copyright (C) 2023 Meituan
// All rights reserved
package com.nt.utils;

import com.nt.common.enums.MatchTypeEnum;
import com.nt.model.res.RoundResultMatchVO;
import org.slf4j.helpers.MessageFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author xiaosiwei
 * @version 1.0
 * @created 2023/3/2 下午3:32
 **/
public class StringBizUtils {

    /**
     * 字符串拼接.
     * eg:
     * StringSpliceUtils.splice("主键为:{}",123) = "主键为:123"
     *
     * @param pattern 拼接模板
     * @param arr     待拼接内容
     * @return 拼接结果
     */
    public static String splice(String pattern, Object... arr) {
        return MessageFormatter.arrayFormat(pattern, arr).getMessage();
    }

    /**
     * 从hash地址中提取相应长度的数字
     *
     * @param hash
     * @param len
     * @return
     */
    public static String extractNum(String hash, Integer len) {
        StringBuilder result = new StringBuilder();
        hash.chars().filter(o -> o >= 48 && o <= 57).forEach(o -> result.append((char) o));
        String str = result.toString();
        return str.substring(str.length() - len);
    }

    public static String simpleUUID() {
        return UUID.randomUUID().toString().toUpperCase().replaceAll("-", "");
    }

    /**
     * 通用匹配结果构建 (6位)
     * @param ticketNumStr 目标字符串
     * @param finalResult 开奖结果
     * @return
     */
    public static List<RoundResultMatchVO> buildRoundResultMatchList(String ticketNumStr, String finalResult) {
        List<RoundResultMatchVO> matchVOList = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            matchVOList.add(RoundResultMatchVO.builder()
                    .code(finalResult.charAt(i))
                    .matchType(ticketNumStr != null && ticketNumStr.charAt(i) == finalResult.charAt(i) ? MatchTypeEnum.YES.getCode() : MatchTypeEnum.NO.getCode())
                    .build());
        }
        return matchVOList;
    }
}