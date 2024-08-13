package com.nt.common.enums;

public enum RedisLockTypeEnum {

    TELEGRAM_CHAT_ID(0, "nt:telegram:update:chat_id:%s", "TG消息更新处理锁-会话维度"),

    TABLE_ID(1, "nt:table:id:%s", "桌子维度-锁"),

    USER_ID(2, "nt:user:id:%s", "用户维度-锁"),

    GAME_CACHE(3, "nt:user:game:cache:%s", "游戏缓存初始化锁"),

    FAST_GAME_QUEUE(4, "nt:game:fast:%s", "快速场坐下锁"),

    WALLET_BIND(5, "nt:chain:wallet_bind:%s", "用户钱包绑定"),

    STAT_SAVE(6, "nt:holdem:player_stat:%s", "德州用户统计数据创建"),
    ;

    private final Integer code;
    private final String key;
    private final String remark;

    RedisLockTypeEnum(Integer code, String key, String remark) {
        this.code = code;
        this.key = key;
        this.remark = remark;
    }

    public Integer getCode() {
        return code;
    }

    public String getKey() {
        return key;
    }

    public String getRemark() {
        return remark;
    }
}
