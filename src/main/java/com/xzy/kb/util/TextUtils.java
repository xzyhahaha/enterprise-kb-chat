package com.xzy.kb.util;

import org.springframework.util.StringUtils;

public final class TextUtils {

    private TextUtils() {
    }

    /**
     * 返回适合接口展示的引用摘要，避免前端一次性展示过长 chunk。
     */
    public static String abbreviate(String text, int maxLength) {
        if (!StringUtils.hasText(text) || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, Math.max(0, maxLength)) + "...";
    }
}
