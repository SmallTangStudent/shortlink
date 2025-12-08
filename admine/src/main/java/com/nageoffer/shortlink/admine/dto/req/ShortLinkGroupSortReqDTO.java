package com.nageoffer.shortlink.admine.dto.req;


import lombok.Data;

/**
 * @Date 2025/12/6 21:38
 * @Author 唐晓聪
 */
//排序dto
@Data
public class ShortLinkGroupSortReqDTO {
    //分组id
    private String gid;
    //传入order
    private Integer sortOrder;
}
