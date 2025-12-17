package com.nageoffer.shortlink.project.toolkit;


import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;

import java.util.Date;
import java.util.Optional;

import static com.nageoffer.shortlink.project.common.constant.ShortLinkConstant.DEFAULT_CACHE_VALID_TIME;

/**
 * @Date 2025/12/17 22:20
 * @Author 唐晓聪
 */
public class LinkUtil {
    /**
     *
     * @param validate   有效期时间
     * @return   有效期时间戳
     */
    public static long getLinkCacheValidTime(Date validate){
        return Optional.ofNullable(validate)
                .map(each-> DateUtil.between(new Date(),each, DateUnit.MS))//有 有效期  则推迟
                .orElse(DEFAULT_CACHE_VALID_TIME);//默认有效期
    }
}
