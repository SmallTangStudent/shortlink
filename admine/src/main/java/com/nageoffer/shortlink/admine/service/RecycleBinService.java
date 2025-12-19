package com.nageoffer.shortlink.admine.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.remote.dto.req.ShortLinkRecycleBinPageReqDTO;
import com.nageoffer.shortlink.admine.remote.dto.resp.ShortLinkPageRespDTO;

/**
 * @Date 2025/12/19 15:07
 * @Author 唐晓聪
 * URL 回收站接口层
 */
public interface RecycleBinService {

    /**
     * 回收站分页查询
     * @param shortLinkRecycleBinPageReqDTO
     * @return
     */
    Result<IPage<ShortLinkPageRespDTO>> pageRecvcleBinShortLink(ShortLinkRecycleBinPageReqDTO shortLinkRecycleBinPageReqDTO);
}
