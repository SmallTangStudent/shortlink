package com.nageoffer.shortlink.admine.controller;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkBatchCreateReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.ShortLinkBaseInfoRespDTO;
import com.nageoffer.shortlink.admine.dto.resp.ShortLinkBatchCreateRespDTO;
import com.nageoffer.shortlink.admine.remote.ShortLinkRemoteService;
import com.nageoffer.shortlink.admine.remote.dto.req.ShortLinkCreateReqDTO;
import com.nageoffer.shortlink.admine.remote.dto.req.ShortLinkPageReqDTO;
import com.nageoffer.shortlink.admine.remote.dto.resp.ShortLinkCreateRespDTO;
import com.nageoffer.shortlink.admine.remote.dto.resp.ShortLinkPageRespDTO;
import com.nageoffer.shortlink.admine.tookit.EasyExcelWebUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Date 2025/12/13 23:32
 * @Author 唐晓聪
 */
@RestController
public class ShortLinkController {
    //TODO后续重构为springcloud  feign
    ShortLinkRemoteService shortLinkRemoteService = new ShortLinkRemoteService() {
    };

    /**
     * 创建短链接
     */
    @PostMapping("/api/short-link/admin/v1/create")
    public Result<ShortLinkCreateRespDTO> addShortLink(@RequestBody ShortLinkCreateReqDTO shortLinkCreateReqDTO) {
        return shortLinkRemoteService.addShortLink(shortLinkCreateReqDTO);

    }
    /**
     * 批量新增短链接
     */
    @PostMapping("/api/short-link/admin/v1/create/batch")
    public void batchAddShortLink(@RequestBody ShortLinkBatchCreateReqDTO requestParam, HttpServletResponse response) {
        Result<ShortLinkBatchCreateRespDTO> shortLinkBatchCreateRespDTOResult = shortLinkRemoteService.batchCreateShortLink(requestParam);
        if (shortLinkBatchCreateRespDTOResult.isSuccess()) {
            //创建成功后要导出
            List<ShortLinkBaseInfoRespDTO> baseLinkInfos = shortLinkBatchCreateRespDTOResult.getData().getBaseLinkInfos();
            EasyExcelWebUtil.write(response, "批量创建短链接-SaaS短链接系统", ShortLinkBaseInfoRespDTO.class, baseLinkInfos);
        }
    }


    /**
     * 查询短链接
     *
     * @param shortLinkPageReqDTO
     * @return
     */
    @GetMapping("/api/short-link/admine/v1/page")
    public Result<IPage<ShortLinkPageRespDTO>> pageShortLink(ShortLinkPageReqDTO shortLinkPageReqDTO) {

        return shortLinkRemoteService.pageShortLink(shortLinkPageReqDTO);
    }
}
