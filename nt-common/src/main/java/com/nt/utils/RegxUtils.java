package com.nt.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class RegxUtils {
//    &id=584264679508&

    /**
     * 正则匹配，并返回所有符合条件的结结果
     *
     * @param source 目标字符串
     * @param regx   正则表达式
     * @return 结果列表
     */
    public static List<String> find(String source, String regx) {
        Pattern pattern = Pattern.compile(regx);
        Matcher matcher = pattern.matcher(source);
        List<String> parameters = new ArrayList<>();
        while (matcher.find()) {
            parameters.add(matcher.group());
        }
        return parameters;
    }

    public static String findOne(String source, String regx) {
       List<String> result = find(source, regx);
       return result.isEmpty() ? null : result.get(0);
    }


    public static Boolean isMatch(String source, String regx){
        Pattern pattern = Pattern.compile(regx);
        Matcher matcher = pattern.matcher(source);
        return matcher.find();
    }

}
