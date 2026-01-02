package com.nageoffer.shortlink.admine.remote.dto.req;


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
public class ShortLinkStatsReqDTO {
    private String fullShortUrl;
    private String gid;
    private String startDate;
    private String endDate;
}
