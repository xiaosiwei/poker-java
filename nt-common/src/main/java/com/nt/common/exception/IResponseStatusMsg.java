// All rights reserved
package com.nt.common.exception;

import com.nt.common.enums.IEnumItem;

/**
 * @version 1.0
 * @created 2023/3/2 下午3:13
 **/
public interface IResponseStatusMsg extends IEnumItem<Integer, String> {
    //通用的枚举类型
    enum APIEnum implements IResponseStatusMsg {
        // 通用码
        SUCCESS(0, "成功"),

        /*
         * 1~999 系统保留, 通用状态码
         */

        /*
         * 1000~1999 通用的服务器异常,thrift RPC之间不进行这类code传递，直接抛异常, 影响API成功率统计
         */
        FAILED(1001, "失败"),
        SERVER_ERROR(1002, "服务器内部错误!"),
        JSON_PARSE_FAILED(1007, "json转换异常!"),
        PARAM_ERROR(2001, "请求参数异常!"),
        STATUS_ERROR(2011, "数据状态异常!"),
        USER_EXPIRE(3004, "登录已失效，请重新登录"),
        USER_AUTH_FAIL_ROOT(3005, "小伙子你想干嘛"),
        USER_AUTH_FAIL(3006, "越权访问!!"),
        ACCOUNT_AUTH_FAIL(3007, "账户越权!!"),
        WALLET_OP_FAIL(4000, "Wallet Op Error."),
        WALLET_ADD_FAIL(4002, "Wallet Add Error."),
        WALLET_NOT_ENOUGH(4003, "钱包余额不足!"),
        INVALID_ORDER(4011, "订单不存在!"),
        BOT_ALREADY_EXIST(4017, "用户已注册机器人!"),
        BOT_NOT_EXIST(4018, "机器人不存在!"),
        USER_DISABLE(4019, "登录失败!"),
        GAME_BUYIN_AMOUNT_ERROR(5003, "带入数量异常!"),
        HOLDEM_TYPE_NOT_EXIST(5004, "无效游戏类型ID!"),
        ALREADY_SET_PAY_PWD(5006, "支付密码已设置过!"),
        ERROR_PAY_PWD(5006, "支付密码错误!"),
        GAME_RULE_INVALID(5007, "无效的游戏规则!"),
        GAME_START_ERROR(5008, "游戏状态异常!"),
        NO_GATHER_WALLET(5010, "代理没有配置归集钱包!"),
        LOCK_FAIL(5011, "加锁失败!"),
        WITHDRAW_FAIL(5014, "提现失败!"),
        BUY_IN_FAIL(5015, "带入失败!"),
        CHARGE_FAIL(5016, "充值失败!"),
        TABLE_BUSI(5018, "该桌已满员!"),
        SEAT_FAIL(5019, "所选座位有玩家!"),
        PLAYING_GAME(5020, "当前玩家正在游戏，操作失败!"),
        GAME_NOT_RUNNING(5021, "该游戏已结束!"),
        NOT_YOUR_ROUND(5022, "当前不是操作轮次!"),
        TABLE_NOT_RUNNING(5023, "该桌子已锁，请联系客服!"),
        INVALID_ACTION(5024, "无效操作!"),
        ERROR_BET_AMOUNT(5025, "无效下注金额!"),
        WITHDRAW_CONF_NOT_EXIST(5026, "平台当前没有配置提现信息!"),
        TABLE_NOT_EXIST(5027, "当前桌子不存在!"),
        DATA_NOT_FROM_TG(5028, "data not from tg!"),
        DATA_TIME_OUT(5029, "用户token超时!"),
        NO_FREE_TABLES(5030, "当前没有可用桌子!"),
        INCUR_ROUND(5031, "保险阶段，当前不允许操作!"),
        IN_OTHER_TABLE(5032, "你已在其它桌，请返回大厅!"),
        ALREADY_SIT_DOWN(5033, "你已在本桌坐下，如有问题，请手动请刷新!"),

        INCR_DATA_ERROR(5034, "保险数据异常，无法操作!"),

        CHAIN_WALLET_NOT_ENOUGH(5035, "链上钱包不足!"),
        FUCK_MSG(9999, "FUCK!!!"),
        ;

        /**
         * 异常编码
         */
        private Integer code;

        /**
         * 异常提示
         */
        private String message;

        APIEnum(Integer code, String message) {
            this.code = code;
            this.message = message;
        }

        public Integer getCode() {
            return code;
        }

        public String getMessage() {
            return message;
        }

        public static boolean isSuccess(Integer code) {
            return SUCCESS.equalByCode(code);
        }
    }

    Integer getCode();

    String getMessage();
}