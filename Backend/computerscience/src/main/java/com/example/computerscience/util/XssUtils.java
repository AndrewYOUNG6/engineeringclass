package com.example.computerscience.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * XSS防护工具类
 */
public class XssUtils {

    /**
     * 使用Jsoup过滤HTML标签，防止XSS攻击
     *
     * @param content 需要过滤的内容
     * @return 过滤后的内容
     */
    public static String stripXss(String content) {
        if (content == null) {
            return null;
        }
        // 使用 simple() 允许简单的文本格式（如 b, i, em, strong, u），但过滤掉 script, iframe, object 等
        // 或者使用 none() 只保留文本
        // 对于搜索关键词和用户名，通常只需要纯文本，使用 none()
        return Jsoup.clean(content, Safelist.none());
    }
}
