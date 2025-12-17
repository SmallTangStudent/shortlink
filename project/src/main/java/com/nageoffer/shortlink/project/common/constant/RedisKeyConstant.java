package com.nageoffer.shortlink.project.common.constant;


/**
 * @Date 2025/12/17 11:48
 * @Author 唐晓聪
 * Redis常量类
 */

public class RedisKeyConstant {
    /**
     * 短链接跳转前缀  key
     */
    public static final String GOTO_SHORT_LINK_KEY = "short-link_goto_%s";
    /**
     * 短链接跳转锁  key
     */
    public static final String LOCK_GOTO_SHORT_LINK_KEY = "short-link_lock_goto_%s";

    /**
     * 短链接空值（就是）跳转前缀  key
     */
    public static final String GOTO_IS_NULL_SHORT_LINK_KEY = "short-link_is-null_goto_%s";
}
