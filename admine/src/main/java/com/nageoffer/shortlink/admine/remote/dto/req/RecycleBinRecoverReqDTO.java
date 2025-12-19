package com.nageoffer.shortlink.admine.remote.dto.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2025/12/18 21:35
 * @Author 唐晓聪
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecycleBinRecoverReqDTO {
    private String gid;
    private String fullShortUrl;
}
