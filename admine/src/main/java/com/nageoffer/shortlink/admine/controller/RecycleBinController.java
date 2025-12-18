package com.nageoffer.shortlink.admine.controller;


import com.nageoffer.shortlink.admine.remote.ShortLinkRemoteService;
import com.nageoffer.shortlink.admine.remote.dto.req.RecycleBinSaveReqDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Date 2025/12/18 21:32
 * @Author 唐晓聪
 */
@RestController
@RequiredArgsConstructor
public class RecycleBinController {
    //TODO后续重构为springcloud  feign
    ShortLinkRemoteService shortLinkRemoteService = new ShortLinkRemoteService() {
    };

    /*
保持到回收站
 */
    @PostMapping("/api/short-link/admine/v1/recycle-bin/save")
    public void save(RecycleBinSaveReqDTO recycleBinSaveReqDTO) {
        shortLinkRemoteService.save(recycleBinSaveReqDTO);
    }
}
