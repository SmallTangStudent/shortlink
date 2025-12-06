package com.nageoffer.shortlink.admine.dao.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @Date 2025/12/6 17:21
 * @Author 唐晓聪
 */
//链接分组实体
@Data
@TableName("t_group")

public class GroupDo {
    private Long id;
    private String gid;
    private String name;
    private String username;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    private Integer delFlag;
}
