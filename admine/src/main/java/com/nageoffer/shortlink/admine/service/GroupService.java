package com.nageoffer.shortlink.admine.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.nageoffer.shortlink.admine.dao.entity.GroupDo;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkGroupSortReqDTO;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkGroupUpdateReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.ShortLinkGroupRespDTO;

import java.util.List;

/**
 * @Date 2025/12/6 17:24
 * @Author 唐晓聪
 */
public interface GroupService extends IService<GroupDo> {
    /**
     * 新增分组
     *  登录场景
     * @param groupname
     */
    void saveGroup(String groupname);

    /**
     * 新增分组
     *  注册场景
     * @param groupname
     */
    void saveGroup(String username,String groupname);

    /**
     * 查询分组列表
     */
    List<ShortLinkGroupRespDTO> getGroups();

    /**
     * 修改分组名称
     */
    void UpdateGroup(ShortLinkGroupUpdateReqDTO groupupdatereqdto);

    /**
     * 删除分组
     */
    void deleteGroup(String gid);

    /**
     * 排序分组列表
     */
    void sortOrderGroup(List<ShortLinkGroupSortReqDTO> groupupdatereqdtos);
}
