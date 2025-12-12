package com.nageoffer.shortlink.project.controller;


import com.nageoffer.shortlink.project.common.convention.result.Result;
import com.nageoffer.shortlink.project.common.convention.result.Results;
import com.nageoffer.shortlink.project.dto.req.ShortLinkCreateReqDTO;
import com.nageoffer.shortlink.project.dto.resp.ShortLinkCreateRespDTO;
import com.nageoffer.shortlink.project.service.ShortLinkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Date 2025/12/10 21:00
 * @Author 唐晓聪
 */
@RestController
@Slf4j
@RequiredArgsConstructor
public class ShortLinkController {

private final ShortLinkService shortLinkService;
    /**
 * 新增短链接
 */
    @PostMapping("/api/short-link/v1/create")
    public Result<ShortLinkCreateRespDTO> addShortLink(@RequestBody ShortLinkCreateReqDTO shortLinkCreateReqDTO) {
        ShortLinkCreateRespDTO shortLinkCreateRespDTO = shortLinkService.addShortLink(shortLinkCreateReqDTO);
        return Results.success(shortLinkCreateRespDTO);
    }
}
