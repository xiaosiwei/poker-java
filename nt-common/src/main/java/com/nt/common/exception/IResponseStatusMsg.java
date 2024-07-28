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
        SERVER_ERROR(1002, "SERVER INTERNAL ERROR"),
        JSON_PARSE_FAILED(1007, "json转换异常"),

        PARAM_CAN_NOT_EMPTY(2000, "参数不能为空"),
        PARAM_ERROR(2001, "request param error"),
        OBJECT_NULL(2010, "实体为空"),
        GAME_SERVER_NOT_FOUND(2016, "无效的游戏服务器"),
        ACCOUNT_INFO_EXIST(2019, "账号信息已存在，请检查是否重复"),
        ACCOUNT_ROLE_NUM_EXCEED(2010, "角色数超过6个"),
        STATUS_ERROR(2011, "Status Error."),
        SIMULATOR_ID_DUPLICATE(2012, "模拟器重复"),
        TRADE_SAME(2013, "存在相同数据交易"),

        LOGIN_REQUIRED(3003, "登录已失效，请重新登录"),
        USER_EXPIRE(3004, "token expire"),
        USER_AUTH_FAIL_ROOT(3005, "小伙子你想干嘛"),
        USER_AUTH_FAIL(3006, "越权访问!!"),
        ACCOUNT_AUTH_FAIL(3007, "账户越权!!"),

        WALLET_OP_FAIL(4000, "Wallet Op Error."),
        WALLET_SUB_FAIL(4001, "Wallet Sub Error."),
        WALLET_ADD_FAIL(4002, "Wallet Add Error."),
        WALLET_NOT_ENOUGH(4003, "Your Wallet amount not enough!"),

        INVALID_CODE(4004, "invalid redeem code"),

        INVALID_ACTIVITY(4005, "invalid activity"),

        INVALID_VIP(4006, "Your vip level is too low to participate in the activity."),

        ALREADY_REDEEM(4007, "You have already participated in this activity, and you can't redeem rewards again."),

        REDEEM_FAIL(4008, "request failed, please try again later."),

        UN_SUPPORTED_WALLET_TYPE(4009, "un supported wallet type"),

        WITHDRAW_LIMIT_EXE(4010, "the withdrawal amount is not within the specified range"),

        INVALID_ORDER(4011, "invalid order"),

        INVALID_NAME_OR_CODE(4012, "The name or code is already used by another guild"),

        GUILD_BUSI(4013, "The guild is currently busy, please try again later."),

        MATIC_FEE_NOT_ENOUGH(4014, "The balance of your in-app wallet is insufficient to cover the transaction fees."),

        MATIC_TO_LOW(4015, "The amount you withdraw must be greater than or equal to 1."),

        D09_TO_LOW(4016, "The amount you withdraw must be greater than or equal to 1000."),

        BOT_ALREADY_EXIST(4017, "This user already has a bot!!!!!!"),

        BOT_NOT_EXIST(4018, "Bot not exist!!!!!!"),

        USER_DISABLE(4019, "Can not login!!!!!!"),

        WALLET_BUSY(4020, "The current recharge channel is quite busy, please try again later!"),

        GAME_ROOM_NOT_EXIST(5001, "Room not exist!"),
        GAME_TABLE_NOT_EXIST(5002, "Table not exist!"),
        GAME_BUYIN_AMOUNT_ERROR(5003, "BuyIn Amount Invalid!!"),
        HOLDEM_TYPE_NOT_EXIST(5004, "Invalid Game Type ID!"),
        HOLDEM_PLAYER_INIT_ERROR(5005, "Player init error!"),

        ALREADY_SET_PAY_PWD(5006, "You have already set pay password!!!"),

        ERROR_PAY_PWD(5006, "Pay password is not correct!!!"),
        GAME_RULE_INVALID(5007, "Invalid game rule!"),
        PLAYER_ACTION_CREATE_ERROR(5007, "Create player action error!"),
        GAME_START_ERROR(5008, "Game start error!"),
        BET_ERROR(5009, "BET ERROR!"),

        NO_GATHER_WALLET(5010, "this admin has no gather wallet!!!!"),

        LOCK_FAIL(5011, "lock fail!"),

        GAME_STATUS_INVALID(5012, "Invalid game status!"),

        CAN_NOT_INCR(5013, "can not incr!"),

        WITHDRAW_FAIL(5014, "withdraw fail!!!!"),

        BUY_IN_FAIL(5015, "buy in fail!"),

        CHARGE_FAIL(5016, "charge fail!"),

        READY_FAIL(5017, "can not join the game!!!!"),

        TABLE_BUSI(5018, "the table is running game!!!!"),

        SEAT_FAIL(5019, "seat has already been taken"),

        PLAYING_GAME(5020, "op fail,you are gaming"),

        GAME_NOT_RUNNING(5021, "The game has already been closed"),

        NOT_YOUR_ROUND(5022, "not your round"),

        TABLE_NOT_RUNNING(5023, "The table has already been closed"),

        INVALID_ACTION(5024, "invalid action"),

        ERROR_BET_AMOUNT(5025, "invalid bet amount"),

        WITHDRAW_CONF_NOT_EXIST(5026, "current plat has no config withdraw info"),

        TABLE_NOT_EXIST(5027, "table not exist!"),

        DATA_NOT_FROM_TG(5028, "data not from tg!"),

        DATA_TIME_OUT(5029, "user auth is timeout!"),

        NO_FREE_TABLES(5030, "There are no free tables!!!!"),

        INCUR_ROUND(5031, "is incur round, can not do action"),

        IN_OTHER_TABLE(5032, "already in other table!!!"),

        ALREADY_SIT_DOWN(5033, "already sit down on this table!!!"),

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