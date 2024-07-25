package com.nt.common.constants;

import java.math.BigDecimal;

public abstract class AppConstant {

    public static final int SUCCESS_CODE = 200; //请求成功统一编码
    public static final int UNKNOW_ERROR_CODE = 500; //系统未知异常错误码

    public static final String SUCCESS_MESS = "success"; //请求成功统一描述

    public static final String ERROR_MESSAGE = "fail"; //请求成功统一编码

    public static final String UNKNOW_ERROR__MESSAGE = "unknow fail"; //请求成功统一编码

    public static final BigDecimal TEN_POW_18 = BigDecimal.valueOf(1_000_000_000_000_000_000L);

    public static final BigDecimal TEN_POW_6 = BigDecimal.valueOf(1_000_000);

    public static final BigDecimal USDT_APPROVE_AMOUNT = BigDecimal.valueOf(10000000000000000L);

    /**
     * 动作类型：游戏ID_动作类型_玩家ID
     */
    public static final String ACTION_EXPIRE_KEY = "%s_%s_%s_%s";

    public static final String ENERGY_ADDR = "TNrK7LjoSGdHNgicXaKtQCJUZXo2T32ooo";

    public static final BigDecimal TRX_FEE = BigDecimal.valueOf(4); //默认4TRX手续费

    public static final BigDecimal ENERGY_FEE = BigDecimal.valueOf(2); //默认4TRX手续费

}
