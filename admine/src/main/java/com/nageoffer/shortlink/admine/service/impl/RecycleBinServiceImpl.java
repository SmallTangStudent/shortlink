package com.nageoffer.shortlink.admine.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.protobuf.ServiceException;
import com.nageoffer.shortlink.admine.common.biz.user.UserContext;
import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.dao.entity.GroupDo;
import com.nageoffer.shortlink.admine.dao.mapper.GroupMapper;
import com.nageoffer.shortlink.admine.remote.ShortLinkRemoteService;
import com.nageoffer.shortlink.admine.remote.dto.req.ShortLinkRecycleBinPageReqDTO;
import com.nageoffer.shortlink.admine.remote.dto.resp.ShortLinkPageRespDTO;
import com.nageoffer.shortlink.admine.service.RecycleBinService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Date 2025/12/19 15:07
 * @Author 唐晓聪
 * URL 回收站接口实现层
 * 在该层做转发---为什么不继续在匿名内部类中进行实现那?因为匿名内部类中只能实现简单的转发，业务逻辑
 */
@Service
@RequiredArgsConstructor
public class RecycleBinServiceImpl implements RecycleBinService {
    //TODO后续重构为springcloud  feign
    ShortLinkRemoteService shortLinkRemoteService = new ShortLinkRemoteService() {
    };
    private final GroupMapper groupMapper;

    @SneakyThrows
    public Result<IPage<ShortLinkPageRespDTO>> pageRecvcleBinShortLink(ShortLinkRecycleBinPageReqDTO shortLinkRecycleBinPageReqDTO) {
        LambdaQueryWrapper<GroupDo> wrapper = Wrappers.lambdaQuery(GroupDo.class)
                .eq(GroupDo::getUsername, UserContext.getUsername())
                .eq(GroupDo::getDelFlag, 0);
        List<GroupDo> list = groupMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            throw new ServiceException("该用户无分组信息");
        }
        shortLinkRecycleBinPageReqDTO.setGidList(list.stream().map(GroupDo::getGid).toList());
        return shortLinkRemoteService.pageRecvcleBinShortLink(shortLinkRecycleBinPageReqDTO);
    }

}
