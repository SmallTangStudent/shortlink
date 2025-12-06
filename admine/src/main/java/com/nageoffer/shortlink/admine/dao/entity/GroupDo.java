package com.nageoffer.shortlink.admine.dao.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import com.nageoffer.shortlink.admine.common.database.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2025/12/6 17:21
 * @Author 唐晓聪
 */
//链接分组实体
@Data
@TableName("t_group")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GroupDo extends BaseDO {
    private Long id;
    private String gid;
    private String name;
    private String username;
    private Integer sortOrder;
}
