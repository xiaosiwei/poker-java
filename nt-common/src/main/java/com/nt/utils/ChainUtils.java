package com.nt.utils;

import com.nt.common.constants.AppConstant;

import java.math.BigDecimal;
import java.math.RoundingMode;


public class ChainUtils {

    public static BigDecimal toPlatformVal(BigDecimal chainVal) {
        if (BigDecimal.ZERO.equals(chainVal)) {
            return BigDecimal.ZERO;
        }
        return chainVal.divide(AppConstant.TEN_POW_18, 18, RoundingMode.DOWN);
    }

    public static BigDecimal toPlatformVal4Usdt(BigDecimal chainVal) {
        if (BigDecimal.ZERO.equals(chainVal)) {
            return BigDecimal.ZERO;
        }
        return chainVal.divide(AppConstant.TEN_POW_6, 6, RoundingMode.DOWN);
    }

    public static BigDecimal toTronPlatformVal(BigDecimal chainVal) {
        if (BigDecimal.ZERO.equals(chainVal)) {
            return BigDecimal.ZERO;
        }
        return chainVal.divide(AppConstant.TEN_POW_6, 8, RoundingMode.DOWN);
    }

    public static BigDecimal toChainVal(BigDecimal platformVal) {
        if (BigDecimal.ZERO.equals(platformVal)) {
            return BigDecimal.ZERO;
        }
        return platformVal.multiply(AppConstant.TEN_POW_18);
    }

    public static BigDecimal toTronChainVal(BigDecimal platformVal) {
        if (BigDecimal.ZERO.equals(platformVal)) {
            return BigDecimal.ZERO;
        }
        return platformVal.multiply(AppConstant.TEN_POW_6);
    }

    public static BigDecimal toChainVal4Usdt(BigDecimal platformVal) {
        if (BigDecimal.ZERO.equals(platformVal)) {
            return BigDecimal.ZERO;
        }
        return platformVal.multiply(AppConstant.TEN_POW_6);
    }


}
