package com.nageoffer.shortlink.project.dao.entity;


/**
 * @Date 2025/12/10 20:29
 * @Author 唐晓聪
 */

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.nageoffer.shortlink.project.common.database.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@TableName("t_link")
@Data
@Builder
@NoArgsConstructor // 生成public无参构造器
@AllArgsConstructor // 生成public全参构造器
public class  ShortLinkDO  extends BaseDO {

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
     * 启用标识 0：启用 1：未启用
     */

    private Integer enableStatus;

    /**
     * 删除时间
     */
    private Long delTime;

    /**
     * 创建类型 0：控制台 1：接口
     */
    private Integer createdType;

    /**
     * 有效期类型 0：永久有效 1：用户自定义
     */
    private Integer validDateType;

    /**
     * 有效期
     */
    private Date validDate;

    /**
     * 描述
     */
    @TableField("`describe`")//与MYsql中的关键字describe(查看表结构)冲突,使用反引号进行对应
    private String describe;

    /**
     * 网站标识
     */
    private  String favicon;

    /**
     * 历史uv
     */
    private Integer totalUv;

    /**
     * 历史pv
     */
    private Integer totalPv;

    /**
     * 历史uip
     */
    private Integer totalUip;

    //为了方便返回给前端所有的信息
    /**
     * 今日PV
     */
    @TableField(exist = false)
    private Integer todayPv;

    /**
     * 今日UV
     */
    @TableField(exist = false)
    private Integer todayUv;

    /**
     * 今日UIP
     */
    @TableField(exist = false)
    private Integer todayUip;
}

