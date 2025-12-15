package com.nageoffer.shortlink.admine.remote.dto.resp;


import lombok.Data;

/**
 * @Date 2025/12/14 23:14
 * @Author 唐晓聪
 * 统计分组短链接数量返回实体
 */
@Data
public class ShortLinkGroupCountQueryRespDTO {
    private String gid;
    private Integer shortLinkCount;
}
