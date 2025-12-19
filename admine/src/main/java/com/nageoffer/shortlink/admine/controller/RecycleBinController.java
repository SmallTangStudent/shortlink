package com.nageoffer.shortlink.admine.controller;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.common.convention.result.Results;
import com.nageoffer.shortlink.admine.remote.ShortLinkRemoteService;
import com.nageoffer.shortlink.admine.remote.dto.req.RecycleBinRecoverReqDTO;
import com.nageoffer.shortlink.admine.remote.dto.req.RecycleBinRemoveReqDTO;
import com.nageoffer.shortlink.admine.remote.dto.req.RecycleBinSaveReqDTO;
import com.nageoffer.shortlink.admine.remote.dto.req.ShortLinkRecycleBinPageReqDTO;
import com.nageoffer.shortlink.admine.remote.dto.resp.ShortLinkPageRespDTO;
import com.nageoffer.shortlink.admine.service.RecycleBinService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Date 2025/12/18 21:32
 * @Author 唐晓聪
 */
@RestController
@RequiredArgsConstructor
public class RecycleBinController {
    private final  RecycleBinService recycleBinService;
    //TODO后续重构为springcloud  feign
    ShortLinkRemoteService shortLinkRemoteService = new ShortLinkRemoteService() {
    };

    /*
回收到回收站
 */
    @PostMapping("/api/short-link/admine/v1/recycle-bin/save")
    public void save(@RequestBody RecycleBinSaveReqDTO recycleBinSaveReqDTO) {
        shortLinkRemoteService.save(recycleBinSaveReqDTO);
    }

    /**
     * 分页查询回收站短链接
     *
     * @param shortLinkRecycleBinPageReqDTO
     * @return
     */
    @GetMapping("/api/short-link/admine/v1/recycle-bin/page")
    public Result<IPage<ShortLinkPageRespDTO>> pageShortLink(ShortLinkRecycleBinPageReqDTO shortLinkRecycleBinPageReqDTO) {
        return recycleBinService.pageRecvcleBinShortLink(shortLinkRecycleBinPageReqDTO);
    }
    /**
     * 恢复回收站的短链接
     */
    @PostMapping("/api/short-link/admine/v1/recycle-bin/recover")
    public Result<Void> recover(@RequestBody RecycleBinRecoverReqDTO recycleBinRecoverReqDTO) {
        shortLinkRemoteService.recover(recycleBinRecoverReqDTO);
        return Results.success();
    }
    @PostMapping("/api/short-link/admin2/v1/recycle-bin/remove")
    public Result<Void> removeRecycleBin(@RequestBody RecycleBinRemoveReqDTO removeReqDTO) {
        shortLinkRemoteService.removeRecycleBin(removeReqDTO);
        return Results.success();
    }
}
