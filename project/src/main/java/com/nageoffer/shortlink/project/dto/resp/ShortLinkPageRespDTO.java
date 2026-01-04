package com.nageoffer.shortlink.project.dto.resp;


import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @Date 2025/12/12 15:41
 * @Author 唐晓聪
 * 分页返回
 */
@Data
public class ShortLinkPageRespDTO {
    /**
     * id
     */
    private Long id;
    /**
     * 域名
     */
    private String domain;
    /**
     * 短链接
     */
    private String shortUri;
    /**
     * 完整短链接
     */
    private String fullShortUrl;
    /**
     * 原始链接
     */
    private String originUrl;
    /**
     * 点击量
     */
    private Integer clickNum;
    /**
     * 分组标识
     */
    private String gid;
    /**
     * 有效期类型 0：永久有效 1：用户自定义
     */
    private int validDateType;
    /**
     * 有效期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date validDate;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;
    /**
     * 描述
     */
    @TableField("`describe`")//与MYsql中的关键字describe(查看表结构)冲突,使用反引号进行对应
    private String describe;
    /**
     * 网站标识
     */
    private String favicon;
    //分页查询的返回参数也要进行修改  在不同的功能中使用不同的字段

    /**
     * 历史uv
     */
    private Integer totalUv;

    /**
     * 今日uv
     */
    private Integer todayUv;

    /**
     * 历史pv
     */
    private Integer totalPv;
    /**
     * 今日pv
     */
    private Integer todayPv;
    /**
     * 历史uip
     */
    private Integer totalUip;
    /**
     * 今日uip
     */
    private Integer todayUip;
}
