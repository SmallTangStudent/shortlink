package com.nageoffer.shortlink.admine.dto.resp;


import lombok.Data;

/**
 * @Date 2025/12/6 22:46
 * @Author 唐晓聪
 * 短链接返组返回实体
 */
@Data
public class ShortLinkGroupRespDTO {
    private String gid;
    private String name;
    private Integer sortOrder;
    /**
     * 分组下短链接数量
     */
    private Integer ShortLinkCount;
}
