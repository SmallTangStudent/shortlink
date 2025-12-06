package com.nageoffer.shortlink.admine.tookit;


import java.security.SecureRandom;
import java.util.Random;

/**
 * @Date 2025/12/6 19:51
 * @Author 唐晓聪
    分组id随机生成器
 */

public final class RandomStringUtil {
    // 包含数字和大小写英文字母的字符池
    private static final String CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final Random RANDOM = new SecureRandom(); // 更安全的随机数生成器

    /**
     * 生成指定长度的随机字符串（包含数字、英文字母）
     * @param length 随机串长度
     * @return 随机字符串
     */
    public static String generateRandomString(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("长度必须大于0");
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            // 随机选取字符池中的字符
            int index = RANDOM.nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(index));
        }
        return sb.toString();
    }

    // 生成6位随机串的快捷方法
    public static String generate6DigitRandomString() {
        return generateRandomString(6);
    }

}
