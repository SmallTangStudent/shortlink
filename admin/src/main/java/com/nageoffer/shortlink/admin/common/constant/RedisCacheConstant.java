package com.nageoffer.shortlink.admin.common.constant;


/**
 * @Date 2025/12/5 11:04
 * @Author 唐晓聪
 */
public class RedisCacheConstant {
    /**
     * 用户注册分布式锁
     */
    public static final String LOCK_USER_REGISTER_KEY="short-link:lock_user_register:";
    /**
     * 分组创建分布式锁
     * 绑定到用户--每个用户限制20
     */
    public static final String LOCK_GROUP_CREAT_KEY="short-link:lock_group_creat:%s";
/**
 * short-link:login:用户登录
 */
    public static final String USER_LOGIN_KEY="short-link:login:";
}
