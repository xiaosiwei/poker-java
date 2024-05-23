package com.nt.utils;

import java.security.SecureRandom;
import java.util.Random;
import java.util.stream.Collectors;


public class RandomCodeUtils {

    public static String genCode(int length){
        String upperAlphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();
        return random.ints(length, 0, upperAlphabet.length())
                .mapToObj(upperAlphabet::charAt)
                .map(Object::toString)
                .collect(Collectors.joining());
    }

    public static final String randomDigitPassword(int n) {
        String digits = "0123456789";
        SecureRandom random = new SecureRandom();
        return random.ints(n, 0, digits.length())
                .mapToObj(digits::charAt)
                .map(Object::toString)
                .collect(Collectors.joining());
    }

    /**
     * 生成随机房间号，从 90000 - 100000
     * @return
     */
    public static final Integer randomRoomNo() {
        Random random = new Random(System.currentTimeMillis());
        int min = 90000;
        int max = 100000;
        return random.nextInt((max - min) + 1) + min;
    }

}
