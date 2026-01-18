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
    public static final String GOTO_SHORT_LINK_KEY = "short-link:goto:%s";
    /**
     * 短链接跳转锁  key
     */
    public static final String LOCK_GOTO_SHORT_LINK_KEY = "short-link:lock:goto:%s";

    /**
     * 短链接空值（就是）跳转前缀  key
     */
    public static final String GOTO_IS_NULL_SHORT_LINK_KEY = "short-link:is-null:goto:%s";

    /**
     * 短链接修改分组 ID 锁前缀 Key
     */
    public static final String LOCK_GID_UPDATE_KEY = "short-link:lock:update-gid_%s";

    /**
     * 短链接延迟队列消费统计 Key
     */
    public static final String DELAY_QUEUE_STATS_KEY = "short-link:delay-queue:stats";
    /**
     * 短链接统计 UV Key
     */
    public static final String STATS_UV_KEY = "short-link:stats:uv:%s";
    /**
     * 短链接统计 UIP Key
     */
    public static final String STATS_UIP_KEY = "short-link:stats:uip:%s";
}
