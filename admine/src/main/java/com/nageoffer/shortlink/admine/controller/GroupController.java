package com.nageoffer.shortlink.admine.controller;


import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.common.convention.result.Results;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkGroupSaveReqDTO;
import com.nageoffer.shortlink.admine.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Date 2025/12/6 19:30
 * @Author 唐晓聪
 */
@RestController
@RequiredArgsConstructor
public class GroupController {
    //构造器注入
    private final GroupService groupService;
    @PostMapping("/api/short-link/v1/group")
    //新增不要通过参数传递信息  ---创建一个实体
    public Result<Void> saveGroup(@RequestBody ShortLinkGroupSaveReqDTO shortLinkGroupSaveReqDTO) {
    groupService.saveGroup(shortLinkGroupSaveReqDTO.getName());
    return Results.success();
}

}
