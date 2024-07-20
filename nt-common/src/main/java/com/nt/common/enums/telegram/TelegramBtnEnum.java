package com.nt.common.enums.telegram;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum TelegramBtnEnum {
    // 语言
    BTN_LANGUAGE("/language", "语言"),
    BTN_LANGUAGE_CHINESE("/language/chinese", "中文"),
    BTN_LANGUAGE_ENGLISH("/language/english", "英文"),
    BTN_HELP("/help", "帮助"),

    // 返回首页
    BTN_START("/start", "返回首页"),

    BTN_BACK("/back", "返回"),

    BTN_WALLET("/wallet", "钱包"),
    BTN_WALLET_LIST("/wallet/list", "钱包-钱包列表"),
    BTN_WALLET_DEF("/wallet/listViewDef", "钱包-修改默认钱包"),
    BTN_WALLET_IMPORT("/wallet/import", "钱包-导入钱包"),
    BTN_WALLET_GENERATE("/wallet/generate", "钱包-生成钱包"),
    BTN_WALLET_UNBIND("/wallet/unbind", "钱包-解绑钱包"),
    BTN_WALLET_EXPORT("/wallet/export", "钱包-导出私钥"),
    BTN_WALLET_WITHDRAW_MATIC("/wallet/withdrawMatic", "钱包-提现Matic"),
    BTN_WALLET_WITHDRAW_ELITEX("/wallet/withdrawEliteX", "钱包-提现EliteX"),
    BTN_WALLET_WITHDRAW_RAFFLE("/wallet/withdrawRaffleTix", "钱包-提现RaffleTix"),

    // ELITE
    BTN_ELITE("/elite", "首页eliter按钮"),
    BTN_ELITE_PLAN("/elite/plan", "查看Elite Plan"),
    BTN_ELITE_ELITE_SUBSCRIPTION("/elite/elite/subscription", "订阅elite"),
    BTN_ELITE_ELITEX_SUBSCRIPTION("/elite/elitex/subscription", "订阅eliteX"),

    // RAFFLE
    BTN_RAFFLE("/raffle", "首页RaffleTix按钮"),
    BTN_RAFFLE_DETAIL("/raffle/detail", "我的Raffle详情"),
    BTN_RAFFLE_CLAIM("/raffle/claim", "Raffle兑奖"),
    BTN_RAFFLE_CLAIM_CONFIRM("/raffle/claim/confirm", "确认兑奖"),
    BTN_RAFFLE_CLAIM_CANCEL("/raffle/claim/cancel", "取消兑奖"),
    BTN_RAFFLE_TODAY("/raffle/today", "今日开奖"),
    BTN_RAFFLE_HISTORY("/raffle/history", "历史开奖"),
    BTN_RAFFLE_RULE("/raffle/rule", "兑奖规则"),

    // 推荐相关
    BTN_REFERRAL("/referral", "首页推荐按钮"),
    ;
    private final String path;
    private final String desc;

    TelegramBtnEnum(String path, String desc) {
        this.path = path;
        this.desc = desc;
    }

    public Boolean equalPath(String path) {
        return this.path.equals(path);
    }

    public static TelegramBtnEnum byPath(String path) {
        if (path == null) {
            return null;
        }
        return Arrays.stream(TelegramBtnEnum.values()).filter(enu -> enu.getPath().equals(path))
                .findFirst().orElse(null);
    }
}
