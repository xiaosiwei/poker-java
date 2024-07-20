package com.nt.common.enums.telegram;

import lombok.Getter;

@Getter
public enum TelegramTextEnum {
    // 语言 及 帮助
    BUTTON_CHINESE("✅中文", "中文"),
    BUTTON_ENGLISH("English", "✅English"),
    BUTTON_LANGUAGE("🇺🇸语言", "🇺🇸Language"),
    BUTTON_HELP("❔帮助", "❔Help"),

    YES("是", "YES"),
    NO("否", "NO"),

    COMPLETED("完成", "Completed"),

    SUCCESS("成功", "Success"),

    FAIL("失败", "Fail"),

    BACK("返回", "back"),

    OPT_ERROR("‼️操作异常", "‼️Operation abnormal"),

    BEGIN_APP("开始", "start"),

    HOME("欢迎来到New Token世界，请在这里开启你的暴富之旅！！！", "Welcome to the world of New Token, start your journey to immense wealth right here!!!"),

    ;
    private final String chinese;
    private final String english;

    TelegramTextEnum(String chinese, String english) {
        this.chinese = chinese;
        this.english = english;
    }

    public String getText(Integer language) {
        if (TelegramLanguageTypeEnum.CHINESE.equalByCode(language)) {
            return getChinese();
        }

        if (TelegramLanguageTypeEnum.ENGLISH.equalByCode(language)) {
            return getEnglish();
        }
        return "";
    }
}
