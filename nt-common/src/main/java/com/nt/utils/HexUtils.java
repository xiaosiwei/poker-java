package com.nt.utils;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.tron.trident.utils.Base58Check;
import org.tron.trident.utils.Numeric;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;



@Slf4j
public class HexUtils {

    public static String hexToBase58(String hexAddress) {
        byte[] addressBytes = Numeric.hexStringToByteArray(hexAddress);
        return Base58Check.bytesToBase58(addressBytes);
    }

    public static String base58ToHex(String base58Address) {
        byte[] addressBytes = Base58Check.base58ToBytes(base58Address);
        return Numeric.toHexString(addressBytes);
    }

    public static String md5Hex(String input) {
        try {
            // 获取一个MessageDigest实例，指定算法为MD5
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 将输入字符串转换为字节数组并进行哈希计算
            byte[] hashInBytes = md.digest(input.getBytes());
            // 将字节数组转换为十六进制格式的字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : hashInBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }

    public static String getTrcHexAddr(String sourceHexAddr) {
        if (null == sourceHexAddr) {
            return "";
        }
        if (sourceHexAddr.startsWith("0x41")) {
            return sourceHexAddr;
        }
        if (sourceHexAddr.startsWith("0x")) {
            return "0x41".concat(sourceHexAddr.substring(2));
        }
        if (sourceHexAddr.startsWith("41")) {
            return "0x".concat(sourceHexAddr);
        }
        return "0x41".concat(sourceHexAddr);
    }

    public static Long trans16To10(String hexStr) {
        return hexStr.startsWith("0x")
                ? Long.parseLong(hexStr.substring(2), 16) : Long.parseLong(hexStr, 16);
    }

    public static BigDecimal trans16ToDecimal(String hexStr) {
        String str = hexStr.startsWith("0x") ? hexStr.substring(2) : hexStr;
        return new BigDecimal(new BigInteger(str, 16));
    }

    public static String hexToString(String hexStr) {
        String temp = hexStr.startsWith("0x") ? hexStr.substring(2) : hexStr;
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < temp.length(); i += 2) {
            String str = temp.substring(i, i + 2);
            output.append((char) Integer.parseInt(str, 16));
        }
        return output.toString();
    }

    public static String stringToHex(String source){
        byte[] bytes = source.getBytes(StandardCharsets.UTF_8);
        StringBuilder hexBuilder = new StringBuilder(2 * bytes.length);
        for(byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if(hex.length() == 1) {
                hexBuilder.append('0'); // 在低位的16进制前面补0，确保总是两位数
            }
            hexBuilder.append(hex);
        }
        return hexBuilder.toString();
    }

    public static <T> T getCallData(String input, Class<T> desClass) {
        if (StringUtils.isBlank(input)) {
            return null;
        }
        try {
            String source = HexUtils.hexToString(input);
            source = source.replaceFirst("data:,", "");
            if (JSON.isValid(source)) {
                log.info("get mint mess: {}", source);
                return JSON.parseObject(source, desClass);
            }
        } catch (Throwable r) {
            log.error("get call date exception，content=" + input, r);
        }
        return null;
    }

    public static List<String> split(String str, int chunkSize) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < str.length(); i += chunkSize) {
            // 当最后一部分小于chunkSize时，就只取剩余的部分。
            result.add(str.substring(i, Math.min(str.length(), i + chunkSize)));
        }
        return result;
    }

    public static String getLastNDigits(String str, int num) {
        String digits = Arrays.stream(str.split(""))
                .filter(StringUtils::isNumeric)
                .collect(Collectors.joining(""));
        return digits.substring(Math.max(0, digits.length() - num));
    }

//    public static void main(String[] args) {
//        System.out.println(getLastNDigits("jksdhfja2sh32d19fjk3h42", 5));
//    }


    public static String trimZero(String str) {
        return str.replaceFirst("^0+", "");
    }

}
