package com.nageoffer.shortlink.admine.remote.dto.resp;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Date 2025/12/31 16:06
 * @Author 唐晓聪
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
/**
 * 短链接监控访问记录返回信息
 */
public class ShortLinkStatsAccessRecordRespDTO {

    /**
     * 用户标识--uuid
     */
    private String user;

    /**
     * 访客类型
     */
    private String uvType;

    /**
     * 浏览器
     */
    private String browser;

    /**
     * 操作系统
     */
    private String os;

    /**
     * IP
     */
    private String ip;

    /**
     * 访问网络
     */
    private String network;

    /**
     * 访问设备
     */
    private String device;

    /**
     * 地区标识
     */
    private String  locale;

    /**
     * 访问时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

}
