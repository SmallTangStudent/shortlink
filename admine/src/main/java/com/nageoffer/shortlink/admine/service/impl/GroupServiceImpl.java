package com.nageoffer.shortlink.admine.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nageoffer.shortlink.admine.common.biz.user.UserContext;
import com.nageoffer.shortlink.admine.common.constant.RedisCacheConstant;
import com.nageoffer.shortlink.admine.common.convention.exception.ClientException;
import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.dao.entity.GroupDo;
import com.nageoffer.shortlink.admine.dao.mapper.GroupMapper;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkGroupSortReqDTO;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkGroupUpdateReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.ShortLinkGroupRespDTO;
import com.nageoffer.shortlink.admine.remote.ShortLinkRemoteService;
import com.nageoffer.shortlink.admine.remote.dto.resp.ShortLinkGroupCountQueryRespDTO;
import com.nageoffer.shortlink.admine.service.GroupService;
import com.nageoffer.shortlink.admine.tookit.RandomStringUtil;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @Date 2025/12/6 17:24
 * @Author 唐晓聪
 * 短链接分组接口实现层
 */
@Service
@RequiredArgsConstructor
public class GroupServiceImpl extends ServiceImpl<GroupMapper, GroupDo> implements GroupService {
    private final RedissonClient redissonClient;
    @Value("${short-link.group.max-num}")
    private Integer maxGroupCount;
    //TODO后续重构为springcloud  feign
    ShortLinkRemoteService shortLinkRemoteService = new ShortLinkRemoteService() {
    };

    /**
     * 登录场景
     * @param groupname
     */
    public void saveGroup(String groupname) {
        saveGroup(UserContext.getUsername(),groupname);
    }

    /**
     * 注册场景
     * @param username
     * @param groupname
     */
    public void saveGroup(String username, String groupname) {
       //设置最大分组数---使用分布式锁
        /**
         * 为什么使用分布式锁那？
         * 这个场景必须加分布式锁，核心原因是：防止多端/多线程并发操作时，突破 “最大分组数” 的限制。
         * 支持多端登录
         */
        RLock lock = redissonClient.getLock(String.format(RedisCacheConstant.LOCK_GROUP_CREAT_KEY, username));

        lock.lock();//上锁
        try {
            //判断分组数量
            LambdaQueryWrapper<GroupDo> wrapper = Wrappers.lambdaQuery(GroupDo.class).eq(GroupDo::getUsername, username).eq(GroupDo::getDelFlag, 0);
            List<GroupDo> doList = baseMapper.selectList(wrapper);
            if (CollUtil.isNotEmpty(doList) &&doList.size()==maxGroupCount)
            {//默认分组是不计数的
                throw new ClientException(String.format("分组数量已满:%s", maxGroupCount));
            }
            String gid;
            do {
                gid = RandomStringUtil.generate6DigitRandomString();
            } while (hasgid(username,gid));//为true就继续生成
            GroupDo groupDo = GroupDo.builder().gid(gid)
                    .name(groupname)
                    .username(username)
                    .sortOrder(0)
                    .build();
            baseMapper.insert(groupDo);
        }finally {
            lock.unlock();
        }

    }

    @Override
    public List<ShortLinkGroupRespDTO> getGroups() {
        //获取的是当前用户的所有的短链接分组列表
        LambdaQueryWrapper<GroupDo> wrapper = Wrappers.lambdaQuery(GroupDo.class)
                .eq(GroupDo::getDelFlag, 0)//生效中的
                .eq(GroupDo::getUsername, UserContext.getUsername())
                .orderByDesc(GroupDo::getSortOrder, GroupDo::getUpdateTime);
        List<GroupDo> doList = baseMapper.selectList(wrapper);
        Result<List<ShortLinkGroupCountQueryRespDTO>> listResult = shortLinkRemoteService.listGroupShortLinkCount(doList.stream().map(GroupDo::getGid).toList());
        List<ShortLinkGroupRespDTO> shortLinkGroupRespDTOList = BeanUtil.copyToList(doList, ShortLinkGroupRespDTO.class);
        shortLinkGroupRespDTOList.forEach(each->{
            Optional<ShortLinkGroupCountQueryRespDTO> first = listResult.getData().stream()
                    .filter(item -> Objects.equals(item.getGid(), each.getGid()))
                    .findFirst();
            first.ifPresent(item->each.setShortLinkCount(first.get().getShortLinkCount()));
        });
        return shortLinkGroupRespDTOList;
    }


    /**
     * 更新分组名
     * @param groupupdatereqdto
     */
    public void UpdateGroup(ShortLinkGroupUpdateReqDTO groupupdatereqdto) {
        LambdaUpdateWrapper<GroupDo> wrapper = Wrappers.lambdaUpdate(GroupDo.class)
                .eq(GroupDo::getGid, groupupdatereqdto.getGid())
                .eq(GroupDo::getUsername, UserContext.getUsername())
                .eq(GroupDo::getDelFlag, 0);
        GroupDo groupDo = new GroupDo();
        groupDo.setGid(groupupdatereqdto.getGid());
        groupDo.setName(groupupdatereqdto.getName());
        baseMapper.update(groupDo, wrapper);
    }

    @Override
    public void deleteGroup(String gid) {
        LambdaUpdateWrapper<GroupDo> wrapper = Wrappers.lambdaUpdate(GroupDo.class)
                .eq(GroupDo::getDelFlag, 0)
                .eq(GroupDo::getUsername, UserContext.getUsername())
                .eq(GroupDo::getGid, gid);
        GroupDo groupDo = new GroupDo();
        groupDo.setGid(gid);
        groupDo.setDelFlag(1);//设置为不可用
        baseMapper.update(groupDo, wrapper);
    }

    @Override
    /**
     * 前端设置好sortorder传过来就是排好序的（拖拉拽）  我们只负责更新
     */
    public void sortOrderGroup(List<ShortLinkGroupSortReqDTO> groupupdatereqdtos) {
       groupupdatereqdtos.forEach(item -> {
           //用来封装要更新的数据
           GroupDo groupDo = new GroupDo();
           groupDo.setSortOrder(item.getSortOrder());
           //where的条件
           LambdaUpdateWrapper<GroupDo> wrapper = Wrappers.lambdaUpdate(GroupDo.class)
                   .eq(GroupDo::getGid, item.getGid())
                   .eq(GroupDo::getUsername, UserContext.getUsername())
                   .eq(GroupDo::getDelFlag, 0);
           //更新数据
           baseMapper.update(groupDo, wrapper);
       });
    }

    public boolean hasgid(String username,String gid) {
        //判断gid是否已经存在
        LambdaQueryWrapper<GroupDo> wrapper = Wrappers.lambdaQuery(GroupDo.class)
                .eq(GroupDo::getGid, gid)
                //确保 “同一个用户下的分组 ID（gid）唯一”，不同用户下的 gid 重复是允许的
                .eq(GroupDo::getUsername,username);
        Object selectOne = baseMapper.selectOne(wrapper);
        return selectOne != null;
    }
}
