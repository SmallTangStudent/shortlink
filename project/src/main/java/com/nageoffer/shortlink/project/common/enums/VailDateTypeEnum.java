package com.nageoffer.shortlink.project.common.enums;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @Date 2025/12/15 19:15
 * @Author 唐晓聪
 * 有效期类型枚举
 */
@RequiredArgsConstructor
public enum VailDateTypeEnum {
    /**
     * 永久有效
     */
    PERMANENT(0),
    /**
     * 自定义
     */
    CUSTOM(1);

    @Getter
    private final int type;//使用它的get方法来获取对应代表的数字
}
