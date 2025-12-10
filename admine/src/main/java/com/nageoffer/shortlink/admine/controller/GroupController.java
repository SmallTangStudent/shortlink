package com.nageoffer.shortlink.admine.controller;


import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.common.convention.result.Results;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkGroupSaveReqDTO;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkGroupSortReqDTO;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkGroupUpdateReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.ShortLinkGroupRespDTO;
import com.nageoffer.shortlink.admine.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Date 2025/12/6 19:30
 * @Author 唐晓聪
 */
@RestController
@RequiredArgsConstructor
public class GroupController {
    //构造器注入
    private final GroupService groupService;

    /**
     * 新增短链接分组
     * @param shortLinkGroupSaveReqDTO
     * @return
     */

    @PostMapping("/api/short-link/admine/v1/group")
    //新增不要通过参数传递信息  ---创建一个实体
    public Result<Void> saveGroup(@RequestBody ShortLinkGroupSaveReqDTO shortLinkGroupSaveReqDTO) {
    groupService.saveGroup(shortLinkGroupSaveReqDTO.getName());
    return Results.success();
}
/**
 *  查询用户的短链接分组列表
 */
@GetMapping("/api/short-link/admine/v1/group")
public Result<List<ShortLinkGroupRespDTO>> getGroups() {
    List<ShortLinkGroupRespDTO> groups = groupService.getGroups();
    return Results.success(groups);
}
/**
 * 修改用户分组名
 */
@PutMapping("/api/short-link/admine/v1/group")
 public Result<Void> UpdateGroup(@RequestBody ShortLinkGroupUpdateReqDTO shortLinkGroupUpdateReqDTO) {
    groupService.UpdateGroup(shortLinkGroupUpdateReqDTO);
    return Results.success();
}
/**
 * 删除用户分组
 */
@DeleteMapping("/api/short-link/admine/v1/group")
    public Result<Void> deleteGroup(@RequestParam String gid) {
    groupService.deleteGroup(gid);
    return Results.success();
    }
    /**
     * 分组排序
     */
    @PutMapping("/api/short-link/admine/v1/group/sort")
    public Result<Void> updateGroup(@RequestBody List<ShortLinkGroupSortReqDTO> groupupdatereqdtos) {
        groupService.sortOrderGroup(groupupdatereqdtos);
      return   Results.success();
    }
}
