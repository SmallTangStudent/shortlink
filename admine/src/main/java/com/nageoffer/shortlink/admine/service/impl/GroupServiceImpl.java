package com.nageoffer.shortlink.admine.service.impl;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nageoffer.shortlink.admine.dao.entity.GroupDo;
import com.nageoffer.shortlink.admine.dao.mapper.GroupMapper;
import com.nageoffer.shortlink.admine.dto.resp.ShortLinkGroupRespDTO;
import com.nageoffer.shortlink.admine.service.GroupService;
import com.nageoffer.shortlink.admine.tookit.RandomStringUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Date 2025/12/6 17:24
 * @Author 唐晓聪
 * 短链接分组接口实现层
 */
@Service
public class GroupServiceImpl extends ServiceImpl<GroupMapper, GroupDo> implements GroupService {

    @Override
    public void saveGroup(String groupname) {
        String gid;
        do {
            gid = RandomStringUtil.generate6DigitRandomString();
        } while (hasgid(gid));//为true就继续生成
        GroupDo groupDo = GroupDo.builder().gid(gid)
                .name(groupname)
                .sortOrder(0)
                .build();
        baseMapper.insert(groupDo);
    }

    @Override
    public List<ShortLinkGroupRespDTO> getGroups() {
        //获取的是当前用户的所有的短链接分组列表
        //TODO  这先写死 后期从当前上下文获取username(redis中)
        LambdaQueryWrapper<GroupDo> wrapper = Wrappers.lambdaQuery(GroupDo.class)
                .eq(GroupDo::getDelFlag, 0)//生效中的
                .eq(GroupDo::getUsername, "txc")
                .orderByDesc(GroupDo::getSortOrder, GroupDo::getUpdateTime);
        List<GroupDo> doList = baseMapper.selectList(wrapper);
        return BeanUtil.copyToList(doList, ShortLinkGroupRespDTO.class);
    }

    public boolean hasgid(String gid) {
        //判断gid是否已经存在
        LambdaQueryWrapper<GroupDo> wrapper = Wrappers.lambdaQuery(GroupDo.class)
                .eq(GroupDo::getGid, gid)
                //TODO 等待网关传回username(token)-不能前端传
                //确保 “同一个用户下的分组 ID（gid）唯一”，不同用户下的 gid 重复是允许的
                .eq(GroupDo::getUsername, null);
        Object selectOne = baseMapper.selectOne(wrapper);
        return selectOne != null;
    }
}
