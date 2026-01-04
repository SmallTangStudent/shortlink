package com.nageoffer.shortlink.admine.remote.dto.req;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

/**
 * @Date 2025/12/12 15:40
 * @Author 唐晓聪
 */
@Data
public class ShortLinkPageReqDTO extends Page {
    //对某个分组进行分，直接传回
private String gid;
    /**
     * 排序标识
     */
    private String orderTag;
}
