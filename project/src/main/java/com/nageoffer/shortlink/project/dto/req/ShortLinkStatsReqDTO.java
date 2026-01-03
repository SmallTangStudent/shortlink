package com.nageoffer.shortlink.project.dto.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2025/12/31 16:01
 * @Author 唐晓聪
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
/**
 * 短链接监控访问记录请求参数
 */
public class ShortLinkStatsReqDTO{
    private String fullShortUrl;
    private String gid;
    private String startDate;
    private String endDate;

}
