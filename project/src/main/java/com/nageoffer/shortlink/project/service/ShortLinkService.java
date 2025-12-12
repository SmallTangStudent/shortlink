package com.nageoffer.shortlink.project.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.nageoffer.shortlink.project.dao.entity.ShortLinkDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkCreateReqDTO;
import com.nageoffer.shortlink.project.dto.resp.ShortLinkCreateRespDTO;

/**
 * @Date 2025/12/10 20:34
 * @Author 唐晓聪
 */
public interface ShortLinkService extends IService<ShortLinkDO> {
    /**
     * 新增短链接
     */
    ShortLinkCreateRespDTO addShortLink(ShortLinkCreateReqDTO shortLinkCreateReqDTO);


}
