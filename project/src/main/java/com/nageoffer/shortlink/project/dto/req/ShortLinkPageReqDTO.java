package com.nageoffer.shortlink.project.dto.req;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nageoffer.shortlink.project.dao.entity.ShortLinkDO;
import lombok.Data;

/**
 * @Date 2025/12/12 15:40
 * @Author 唐晓聪
 */
@Data
public class ShortLinkPageReqDTO extends Page<ShortLinkDO> {
    //对某个分组进行分，直接传回
    /**
     * 分组标识
     */
    private String gid;
    /**
     * 排序标识（按那个字段进行排序）
     */
    private String orderByTage;
}
