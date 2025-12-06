package com.nageoffer.shortlink.admine.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.nageoffer.shortlink.admine.dao.entity.GroupDo;

/**
 * @Date 2025/12/6 17:24
 * @Author 唐晓聪
 */
public interface GroupService extends IService<GroupDo> {
void saveGroup(String groupname);
}
