package com.nageoffer.shortlink.project.common.constant;


/**
 * @Date 2025/12/17 22:28
 * @Author 唐晓聪
 * 短链接常量类
 */
public class ShortLinkConstant {
    /**
     * 永久短链接默认有效时间，默认一个月
     */
    public static final long DEFAULT_CACHE_VALID_TIME = 30 * 24 * 60 * 60 * 1000;

    /**
     * 高德获取地区接口地址
     */
    public static final String  AMAP_REMOTE_URL="https://restapi.amap.com/v3/ip";
}
