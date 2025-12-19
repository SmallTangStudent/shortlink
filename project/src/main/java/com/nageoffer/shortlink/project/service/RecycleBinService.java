package com.nageoffer.shortlink.project.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nageoffer.shortlink.project.dao.entity.ShortLinkDO;
import com.nageoffer.shortlink.project.dto.req.RecycleBinRecoverReqDTO;
import com.nageoffer.shortlink.project.dto.req.RecycleBinRemoveReqDTO;
import com.nageoffer.shortlink.project.dto.req.RecycleBinSaveReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkRecycleBinPageReqDTO;
import com.nageoffer.shortlink.project.dto.resp.ShortLinkPageRespDTO;

/**
 * @Date 2025/12/18 21:37
 * @Author 唐晓聪
 */
public interface RecycleBinService extends IService<ShortLinkDO> {

    void save(RecycleBinSaveReqDTO recycleBinSaveReqDTO);

    IPage<ShortLinkPageRespDTO> pageShortLink(ShortLinkRecycleBinPageReqDTO shortLinkRecycleBinPageReqDTO);

    void recoverRecycleBin(RecycleBinRecoverReqDTO recoverReqDTO);

    void removeRecycleBin(RecycleBinRemoveReqDTO removeReqDTO);
}
