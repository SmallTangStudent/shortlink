package com.nageoffer.shortlink.project.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.Week;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.protobuf.ServiceException;
import com.nageoffer.shortlink.project.common.constant.RedisKeyConstant;
import com.nageoffer.shortlink.project.common.convention.exception.ClientException;
import com.nageoffer.shortlink.project.common.enums.VailDateTypeEnum;
import com.nageoffer.shortlink.project.dao.entity.*;
import com.nageoffer.shortlink.project.dao.mapper.*;
import com.nageoffer.shortlink.project.dto.biz.ShortLinkStatsRecordDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkBatchCreateReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkCreateReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkPageReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkUpdateReqDTO;
import com.nageoffer.shortlink.project.dto.resp.*;
import com.nageoffer.shortlink.project.mq.producer.DelayShortLinkStatsProducer;
import com.nageoffer.shortlink.project.service.LinkStatsTodayService;
import com.nageoffer.shortlink.project.service.ShortLinkService;
import com.nageoffer.shortlink.project.toolkit.HashUtil;
import com.nageoffer.shortlink.project.toolkit.LinkUtil;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.readwritesplitting.exception.checker.DuplicateDataSourceException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static com.nageoffer.shortlink.project.common.constant.RedisKeyConstant.*;
import static com.nageoffer.shortlink.project.common.constant.ShortLinkConstant.AMAP_REMOTE_URL;

/**
 * @Date 2025/12/10 20:46
 * @Author 唐晓聪
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ShortLinkServiceImpl extends ServiceImpl<ShortLinkMapper, ShortLinkDO> implements ShortLinkService {
    private final RBloomFilter<String> rBloomFilter;
    private final StringRedisTemplate stringRedisTemplate;
    private final ShortLinkGotoMapper shortLinkGotoMapper;
    private final RedissonClient redissonClient;
    //统计监控
    private final LinkAccessStatsMapper linkAccessStatsMapper;
    //统计地区访问统计
    private final LinkLocaleStatsMapper linkLocaleStatsMapper;
    private final LinkStatsTodayService linkStatsTodayService;

    //把高德平台key注入
    @Value("${short-link.stats.locale.amap-key}")
    private String statsLocalAmapkey;
    //设置默认域名--前端不用再传
    @Value("${short-link.domain.default}")
    private String createShortLinkDefaultDomain;
    //统计访问短链接的操作系统
    private final LinkOsStatsMapper linkOsStatsMapper;
    //统计访问短链接的浏览器
    private final LinkBrowserStatsMapper linkBrowserStatsMapper;
    //访问短链接的日志---高频IP
    private final LinkAccessLogsMapper linkAccessLogsMapper;
    //访问短链接的设备
    private final LinkDeviceStatsMapper linkDeviceStatsMapper;
    //访问短链接的网络类型
    private final LinkNetworkStatsMapper linkNetworkStatsMapper;
    //每日访问统计
    private final LinkStatsTodayDOMapper linkStatsTodayDOMapper;

    private final DelayShortLinkStatsProducer delayShortLinkStatsProducer;

    @Value("${short-link.stats.locale.amap-key}")
    private String statsLocaleAmapKey;
    /**
     * 添加短链接
     *
     * @param shortLinkCreateReqDTO
     * @return
     */
    @Override

    public ShortLinkCreateRespDTO addShortLink(ShortLinkCreateReqDTO shortLinkCreateReqDTO) {
        //加个前置校验----过期时间不能小于当前时间
        if (shortLinkCreateReqDTO.getValidDate().before(new Date())) {
            throw new ClientException("过期时间不能小于当前时间");
        }

        //先复制简单的属性
        ShortLinkDO linkDO = BeanUtil.toBean(shortLinkCreateReqDTO, ShortLinkDO.class);
        String suffix = generateSuffix(shortLinkCreateReqDTO);//生成短链接--短码
        String fullshortlink = createShortLinkDefaultDomain + '/' + suffix;//设置默认域名
        linkDO.setShortUri(suffix);
        linkDO.setDomain(createShortLinkDefaultDomain);
        linkDO.setFullShortUrl(fullshortlink);//完整短链接
        linkDO.setEnableStatus(0);
        linkDO.setTotalPv(0);
        linkDO.setTotalUv(0);
        linkDO.setTotalUip(0);
        linkDO.setDelTime(0L);
        //其余属性已经复制过去
//        linkDO.setCreatedType(shortLinkCreateReqDTO.getCreatedType());
//        linkDO.setValidDateType(shortLinkCreateReqDTO.getValidDateType());
//        linkDO.setValidDate(shortLinkCreateReqDTO.getValidDate());
        linkDO.setFavicon(getFavicon(shortLinkCreateReqDTO.getOriginUrl()));
        ShortLinkGotoDO linkGotoDO = ShortLinkGotoDO.builder()
                .fullShortUrl(fullshortlink)
                .gid(linkDO.getGid())
                .build();
        try {
            baseMapper.insert(linkDO);
        } catch (DuplicateKeyException e) {
            // 已经误判的短链接如何处理
            //redis中存在
            //redis中不存在
            //查数据库--因为insert爆唯一异常不一定是短链接这一个唯一约束发生了异常,可能是其他唯一约束异常,所以判断数据库
            LambdaQueryWrapper<ShortLinkDO> wrapper = Wrappers.lambdaQuery(ShortLinkDO.class)
                    .eq(ShortLinkDO::getFullShortUrl, linkDO.getFullShortUrl());
            ShortLinkDO selectOne = baseMapper.selectOne(wrapper);
            if (selectOne != null) {
                log.warn("短链接:{}重复入库", fullshortlink);//完整短链接有唯一索引进行保（防止高并发进行缓存穿透--时间差)
                throw new DuplicateDataSourceException(fullshortlink);
            }
        }
        rBloomFilter.add(fullshortlink);//布隆过滤器---只是加入了布隆过滤器
        //添加到link_goto的表中---以fullshortlink为分片键
        shortLinkGotoMapper.insert(linkGotoDO);
        //添加后做缓存预热
        long cacheValidTime = LinkUtil.getLinkCacheValidTime(linkDO.getValidDate());
        // 确保缓存时间不为负数或零
        if (cacheValidTime <= 0) {
            cacheValidTime = 1; // 最小有效时间
        }
        stringRedisTemplate.opsForValue().set
                (String.format(GOTO_SHORT_LINK_KEY, fullshortlink),
                        shortLinkCreateReqDTO.getOriginUrl(),
                        cacheValidTime,
                        TimeUnit.MILLISECONDS);
        return ShortLinkCreateRespDTO.builder()
                //TODO 暂时写死,后期有域名管理进行替代
                .fullShortUrl("http://" + linkDO.getFullShortUrl())
                .gid(linkDO.getGid())
                .originUrl(linkDO.getOriginUrl())
                .build();
    }

    /**
     * 分页查询短链接
     *
     * @param shortLinkPageReqDTO
     * @return
     */
    @Override
    public IPage<ShortLinkPageRespDTO> pageShortLink(ShortLinkPageReqDTO shortLinkPageReqDTO) {
//        LambdaQueryWrapper<ShortLinkDO> wrapper = Wrappers.lambdaQuery(ShortLinkDO.class)
//                .eq(ShortLinkDO::getGid, shortLinkPageReqDTO.getGid())
//                .eq(ShortLinkDO::getEnableStatus, 0)
//                .eq(ShortLinkDO::getDelFlag, 0)
//                .orderByDesc(ShortLinkDO::getCreateTime);
//
//        IPage<ShortLinkDO> resultpage = baseMapper.selectPage(shortLinkPageReqDTO, wrapper);
        IPage<ShortLinkDO> resultPage = baseMapper.pageLink(shortLinkPageReqDTO);
        return resultPage.convert(each -> {
            ShortLinkPageRespDTO result = BeanUtil.toBean(each, ShortLinkPageRespDTO.class);
            //TODO 暂时默认http
            result.setDomain("http://" + result.getDomain());
            return result;
        });


    }

    /**
     * 查询分组内短链接数量
     *
     * @param requestparm
     * @return
     */
    public List<ShortLinkGroupCountQueryRespDTO> listGroupShortLinkCount(List<String> requestparm) {
        QueryWrapper<ShortLinkDO> queryWrapper = Wrappers.query(new ShortLinkDO())
                .select("gid as gid,count(*) as shortLinkCount")
                .eq("enable_status", 0)
                .eq("del_flag", 0)
                .eq("del_time", 0L)
                .in("gid", requestparm)
                .groupBy("gid");
        List<Map<String, Object>> maps = baseMapper.selectMaps(queryWrapper);
        return BeanUtil.copyToList(maps, ShortLinkGroupCountQueryRespDTO.class);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateShortLink(ShortLinkUpdateReqDTO shortLinkUpdateReqDTO) {
        //一般是从gid是否改变进行分别处理
        LambdaQueryWrapper<ShortLinkDO> wrapper = Wrappers.lambdaQuery(ShortLinkDO.class)
                .eq(ShortLinkDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                .eq(ShortLinkDO::getEnableStatus, 0)
                .eq(ShortLinkDO::getGid, shortLinkUpdateReqDTO.getOriginGid())
                .eq(ShortLinkDO::getDelFlag, 0);
        //上边先查原始的gid是否存在
        ShortLinkDO selectOne = baseMapper.selectOne(wrapper);
        if (selectOne == null) {
            throw new ClientException("短链接记录不存在");
        }
        //设置修改的属性---封装好要修改或者添加的实体
        ShortLinkDO linkDO = ShortLinkDO.builder()
                .fullShortUrl(selectOne.getFullShortUrl())
                .domain(selectOne.getDomain())
                .clickNum(selectOne.getClickNum())
                .gid(shortLinkUpdateReqDTO.getGid())
                .shortUri(selectOne.getShortUri())
                .favicon(selectOne.getFavicon())
                .createdType(selectOne.getCreatedType())
                .enableStatus(selectOne.getEnableStatus())
                .originUrl(shortLinkUpdateReqDTO.getOriginUrl())
                .describe(shortLinkUpdateReqDTO.getDescribe())
                .validDate(shortLinkUpdateReqDTO.getValidDate())
                .validDateType(shortLinkUpdateReqDTO.getValidDateType())
                .delTime(0L)
                .build();
        //原始gid存在---判断gid是否更改
        if (Objects.equals(selectOne.getGid(), shortLinkUpdateReqDTO.getGid())) {
            //新旧gig一样则返回1---修改的其他属性
            //设置条件
            LambdaUpdateWrapper<ShortLinkDO> updateWrapper = Wrappers.lambdaUpdate(ShortLinkDO.class)
                    .eq(ShortLinkDO::getGid, shortLinkUpdateReqDTO.getGid())//gid不变
                    .eq(ShortLinkDO::getEnableStatus, 0)
                    .eq(ShortLinkDO::getDelFlag, 0)
                    .eq(ShortLinkDO::getFullShortUrl, selectOne.getFullShortUrl()) //差的是原始的短链接
                    //set是满足什么条件进行赋值什么---有效期的赋值----当永久有效时则将有效期置为null
                    .set(Objects.equals(shortLinkUpdateReqDTO.getValidDateType(), VailDateTypeEnum.PERMANENT.getType()), ShortLinkDO::getValidDate, null);
            baseMapper.update(linkDO, updateWrapper);
        } else {
            //防止并发的修改---写锁
            RReadWriteLock readWriteLock = redissonClient.getReadWriteLock(String.format(LOCK_GID_UPDATE_KEY, shortLinkUpdateReqDTO.getFullShortUrl()));
            RLock rLock = readWriteLock.writeLock();
            if (!rLock.tryLock()){//尝试上锁
                throw new ClientException("短链接正在被访问");
            }//无论无何要释放锁---final---使用try-catch
           try {
               //新旧的id不一样--进行了id更改  要删除再添加----相当于联表了
               //设置查询条件
               LambdaUpdateWrapper<ShortLinkDO> updateWrapper = Wrappers.lambdaUpdate(ShortLinkDO.class)
                       .eq(ShortLinkDO::getGid, selectOne.getGid())//使用旧的gid进行修改
                       .eq(ShortLinkDO::getEnableStatus, 0)
                       .eq(ShortLinkDO::getDelFlag, 0)
                       .eq(ShortLinkDO::getDelTime, 0L)
                       .eq(ShortLinkDO::getFullShortUrl, selectOne.getFullShortUrl());
               //设置要更改的条件
               ShortLinkDO delShortLink = ShortLinkDO.builder()
                       .delTime(System.currentTimeMillis())
                       .build();
               delShortLink.setDelFlag(1);
               baseMapper.update(delShortLink, updateWrapper);//更新操作---更新就相当于逻辑删除
               //上述查询进行删除-----修改逻辑  直接修改---不再使用mybatisplus的原始地delete
//            baseMapper.delete(updateWrapper);
               //添加新元素
               baseMapper.insert(linkDO);
               //添加成功后---full_short_url和gid的原本映射关系需要重构（已在link表中进行修改）
               // ---他们的关系--找到对应的表--today---logs---stats---goto---


               //today表的分表依据是gid，所以gid发生改变要从新划分表，所以要进行删除重新添加
               LambdaQueryWrapper<LinkStatsTodayDO> statsTodayQueryWrapper = Wrappers.lambdaQuery(LinkStatsTodayDO.class)
                       .eq(LinkStatsTodayDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(LinkStatsTodayDO::getGid, selectOne.getGid())
                       .eq(LinkStatsTodayDO::getDelFlag, 0);
               List<LinkStatsTodayDO> linkStatsTodayDOList = linkStatsTodayDOMapper.selectList(statsTodayQueryWrapper);
               if (CollUtil.isNotEmpty(linkStatsTodayDOList)) {
                   linkStatsTodayDOMapper.deleteBatchIds(linkStatsTodayDOList.stream()
                           .map(LinkStatsTodayDO::getId)
                           .toList()
                   );
                   linkStatsTodayDOList.forEach(each -> each.setGid(shortLinkUpdateReqDTO.getGid()));
                   linkStatsTodayService.saveBatch(linkStatsTodayDOList);
               }

               //goto表---按照FullShortUrl进行的分表  按理说应该是直接修改的
               //但是goto表是一个一一映射表 在这里gid不是基础属性,而是映射关系,一个改变则映射就发生了改变,所以要进行删除再添加
               LambdaQueryWrapper<ShortLinkGotoDO> linkGotoQueryWrapper = Wrappers.lambdaQuery(ShortLinkGotoDO.class)
                       .eq(ShortLinkGotoDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(ShortLinkGotoDO::getGid, selectOne.getGid());//原始gid
               ShortLinkGotoDO shortLinkGotoDO = shortLinkGotoMapper.selectOne(linkGotoQueryWrapper);
               shortLinkGotoMapper.deleteById(shortLinkGotoDO.getId());
               shortLinkGotoDO.setGid(shortLinkUpdateReqDTO.getGid());
               shortLinkGotoMapper.insert(shortLinkGotoDO);

               //access_stats表--没有分表--按小时维度进行的统计
               LambdaUpdateWrapper<LinkAccessStatsDO> linkAccessStatsUpdateWrapper = Wrappers.lambdaUpdate(LinkAccessStatsDO.class)
                       .eq(LinkAccessStatsDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(LinkAccessStatsDO::getGid, selectOne.getGid())
                       .eq(LinkAccessStatsDO::getDelFlag, 0);
               LinkAccessStatsDO linkAccessStatsDO = LinkAccessStatsDO.builder()
                       .gid(shortLinkUpdateReqDTO.getGid())
                       .build();
               //满足条件的全部更新
               linkAccessStatsMapper.update(linkAccessStatsDO, linkAccessStatsUpdateWrapper);

               //地区表  ---没有分表---直接更新
               LambdaUpdateWrapper<LinkLocaleStatsDO> linkLocaleStatsUpdateWrapper = Wrappers.lambdaUpdate(LinkLocaleStatsDO.class)
                       .eq(LinkLocaleStatsDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(LinkLocaleStatsDO::getGid, selectOne.getGid())
                       .eq(LinkLocaleStatsDO::getDelFlag, 0);
               LinkLocaleStatsDO linkLocaleStatsDO = LinkLocaleStatsDO.builder()
                       .gid(shortLinkUpdateReqDTO.getGid())
                       .build();
               linkLocaleStatsMapper.update(linkLocaleStatsDO, linkLocaleStatsUpdateWrapper);

               //系统表 ---直接更新
               LambdaUpdateWrapper<LinkOsStatsDO> linkOsStatsUpdateWrapper = Wrappers.lambdaUpdate(LinkOsStatsDO.class)
                       .eq(LinkOsStatsDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(LinkOsStatsDO::getGid, selectOne.getGid())
                       .eq(LinkOsStatsDO::getDelFlag, 0);
               LinkOsStatsDO linkOsStatsDO = LinkOsStatsDO.builder()
                       .gid(shortLinkUpdateReqDTO.getGid())
                       .build();
               linkOsStatsMapper.update(linkOsStatsDO, linkOsStatsUpdateWrapper);

               //浏览器表--直接更新
               LambdaUpdateWrapper<LinkBrowserStatsDO> linkBrowserStatsUpdateWrapper = Wrappers.lambdaUpdate(LinkBrowserStatsDO.class)
                       .eq(LinkBrowserStatsDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(LinkBrowserStatsDO::getGid, selectOne.getGid())
                       .eq(LinkBrowserStatsDO::getDelFlag, 0);
               LinkBrowserStatsDO linkBrowserStatsDO = LinkBrowserStatsDO.builder()
                       .gid(shortLinkUpdateReqDTO.getGid())
                       .build();
               linkBrowserStatsMapper.update(linkBrowserStatsDO, linkBrowserStatsUpdateWrapper);
               //设备表直接更新
               LambdaUpdateWrapper<LinkDeviceStatsDO> linkDeviceStatsUpdateWrapper = Wrappers.lambdaUpdate(LinkDeviceStatsDO.class)
                       .eq(LinkDeviceStatsDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(LinkDeviceStatsDO::getGid, selectOne.getGid())
                       .eq(LinkDeviceStatsDO::getDelFlag, 0);
               LinkDeviceStatsDO linkDeviceStatsDO = LinkDeviceStatsDO.builder()
                       .gid(shortLinkUpdateReqDTO.getGid())
                       .build();
               linkDeviceStatsMapper.update(linkDeviceStatsDO, linkDeviceStatsUpdateWrapper);
               //网络表--直接更新
               LambdaUpdateWrapper<LinkNetworkStatsDO> linkNetworkStatsUpdateWrapper = Wrappers.lambdaUpdate(LinkNetworkStatsDO.class)
                       .eq(LinkNetworkStatsDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(LinkNetworkStatsDO::getGid, selectOne.getGid())
                       .eq(LinkNetworkStatsDO::getDelFlag, 0);
               LinkNetworkStatsDO linkNetworkStatsDO = LinkNetworkStatsDO.builder()
                       .gid(shortLinkUpdateReqDTO.getGid())
                       .build();
               linkNetworkStatsMapper.update(linkNetworkStatsDO, linkNetworkStatsUpdateWrapper);
               //日志表 直接更新
               LambdaUpdateWrapper<LinkAccessLogsDO> linkAccessLogsUpdateWrapper = Wrappers.lambdaUpdate(LinkAccessLogsDO.class)
                       .eq(LinkAccessLogsDO::getFullShortUrl, shortLinkUpdateReqDTO.getFullShortUrl())
                       .eq(LinkAccessLogsDO::getGid, selectOne.getGid())
                       .eq(LinkAccessLogsDO::getDelFlag, 0);
               LinkAccessLogsDO linkAccessLogsDO = LinkAccessLogsDO.builder()
                       .gid(shortLinkUpdateReqDTO.getGid())
                       .build();
               linkAccessLogsMapper.update(linkAccessLogsDO, linkAccessLogsUpdateWrapper);
           }
           finally {
               //释放锁
               rLock.unlock();
           }
        }
        //解决更新短链接（超出了有效期）后还能访问的情况-----删除redis即可--让他访问数据库---数据库层面有判断逻辑
        if (!Objects.equals(shortLinkUpdateReqDTO.getValidDateType(), selectOne.getValidDateType()) || !Objects.equals(shortLinkUpdateReqDTO.getValidDate(), selectOne.getValidDate())) {
            //判断有效期类型和有效期时间是否发生了改，如果发生了改变则删除原redis中的记录
            stringRedisTemplate.delete(RedisKeyConstant.GOTO_SHORT_LINK_KEY + shortLinkUpdateReqDTO.getFullShortUrl());
//同时可能还得删除空记录---原本是过期的---加入到redis中的isnull中
            if (selectOne.getValidDate() != null && selectOne.getValidDate().before(new Date())) {
                //判断更新的是否是合法的数据
                if (Objects.equals(shortLinkUpdateReqDTO.getValidDateType(), VailDateTypeEnum.PERMANENT.getType()) || shortLinkUpdateReqDTO.getValidDate().after(new Date())) {
                    stringRedisTemplate.delete(GOTO_IS_NULL_SHORT_LINK_KEY + shortLinkUpdateReqDTO.getFullShortUrl());
                }
            }
        }

    }

    /**
     * 短链接跳转原始链接
     *
     * @param shortUri 短链接后缀
     * @param request  请求
     * @param response 响应
     */
    @SneakyThrows
    @Override
    /**
     * 我们在这需要建立路由表----因为给我们短链接要找到长连接--需要遍历link所有表--效率底下
     * 但是我们的link表是以gid为分片键，所以建立路由表(由完整短链接为分片键) 通过完整短链接来获取到gid
     * 通过gid来获取长链接
     */
    //通过短链接获取gid---通过link_goto表
    public void restoreUrl(String shortUri, ServletRequest request, ServletResponse response) {
        //
        //shortUri只是短链接的后缀
        String serverName = request.getServerName();//通过请求获取域名进行拼接
        //对端口进行加工
        String serverPort = Optional.of(request.getServerPort())
                .filter(each -> !Objects.equals(each, 80))
                .map(String::valueOf)
                .map(each -> ":" + each)
                .orElse("");
        //获取完整短链接=====带上端口号
        String fullshortUri = serverName + serverPort + "/" + shortUri;
        String originalLink = stringRedisTemplate.opsForValue().get(String.format(GOTO_SHORT_LINK_KEY, fullshortUri));
        if (StrUtil.isNotBlank(originalLink)) {
            //跳转则更新监控值
//            shortLinkStats(fullshortUri, null, request, response);
            ShortLinkStatsRecordDTO statsRecord = buildLinkStatsRecordAndSetUser(fullshortUri, request, response);
            shortLinkStats(fullshortUri, null, statsRecord);
            ((HttpServletResponse) response).sendRedirect(originalLink);
            return;
        }
        //上边是缓存中存在的场景
        //缓存中不存在----缓存击穿/缓存穿透---先进行缓存穿透判断(缓存数据库都不存在)
        /**
         * 缓存穿透：先判断缓存中是否存在---再判断布隆过滤器---为空则表示不存在（有可能误判，不存在在数据库，但是返回了存在----（无论是否误判）将对应的值都进行保存）
         * 布隆过滤器返回不存在，则直接返回空，存在则进入下一步（解决布隆过滤器的误判）
         * 判断返回的key是否有空值（设置好空串的前缀）直接进行get判断是空串则返回
         */
//查完缓存查布隆
        if (!rBloomFilter.contains(fullshortUri)) {
            //布隆过滤器没有  数据库一定没有
            //所以直接进行重定向到找不到的页面
            ((HttpServletResponse) response).sendRedirect("/page/notfound");
            return;
        }
        //布隆中有  也不一定 数据库中真存在 ---  在判断在布隆中的是否是空值
        String gotoIsNullShortLink = stringRedisTemplate.opsForValue().get(String.format(GOTO_IS_NULL_SHORT_LINK_KEY, fullshortUri));
        if (StrUtil.isNotBlank(gotoIsNullShortLink)) {
            //说明有空值---排除了布隆的误判
            ((HttpServletResponse) response).sendRedirect("/page/notfound");
            return;
        }
        //下边说明数据库中真的存在---访问数据库(通过加锁--防止打爆数据库---变成了缓存击穿)
        //下边是缓存击穿--通过上锁来破解
        //如果redis中为空----热点key失效（缓存过期）则防止大量涌入数据库失效,则加分布式锁
        //获取锁
        RLock lock = redissonClient.getLock(String.format(LOCK_GOTO_SHORT_LINK_KEY, fullshortUri));
        lock.lock();//上锁
        try {
            //双重判定锁----因为第一个上锁的已经将它插入到了redis中(可能其他排队的不知已经存入缓存了)
            originalLink = stringRedisTemplate.opsForValue().get(String.format(GOTO_SHORT_LINK_KEY, fullshortUri));
            if (StrUtil.isNotBlank(originalLink)) {
              //  shortLinkStats(fullshortUri, null, request, response);
                ShortLinkStatsRecordDTO statsRecord = buildLinkStatsRecordAndSetUser(fullshortUri, request, response);
                shortLinkStats(fullshortUri, null, statsRecord);
                ((HttpServletResponse) response).sendRedirect(originalLink);
                return;
            }//双重判断不为空 则直接跳转
            LambdaQueryWrapper<ShortLinkGotoDO> linkGotoQueryWrapper = Wrappers.lambdaQuery(ShortLinkGotoDO.class)
                    .eq(ShortLinkGotoDO::getFullShortUrl, fullshortUri);
            ShortLinkGotoDO shortLinkGotoDO = shortLinkGotoMapper.selectOne(linkGotoQueryWrapper);
            if (shortLinkGotoDO == null) {
                //严肃来说此次需要进行封控--出现第一次存入redis中空值---通过key进行区分
                //空值设置有效时间
                stringRedisTemplate.opsForValue()
                        .set(String.format(GOTO_IS_NULL_SHORT_LINK_KEY, fullshortUri),
                                "-",
                                30,
                                TimeUnit.MILLISECONDS);
                return;
            }
            //通过gid来找长链接-----link表
            LambdaQueryWrapper<ShortLinkDO> queryWrapper = Wrappers.lambdaQuery(ShortLinkDO.class)
                    .eq(ShortLinkDO::getGid, shortLinkGotoDO.getGid())
                    .eq(ShortLinkDO::getEnableStatus, 0)
                    .eq(ShortLinkDO::getFullShortUrl, fullshortUri)
                    .eq(ShortLinkDO::getDelFlag, 0);
            ShortLinkDO selectOne = baseMapper.selectOne(queryWrapper);
            if (selectOne == null || (selectOne.getValidDate() != null && selectOne.getValidDate().before(new Date()))) {//没有信息或者失效赋为空值--因为现在是布隆中有数据库中无或失效
                //查到的短链接不一定都是有效，可能是已经过了有效期的---判断
                //失效的也摄入空值
                stringRedisTemplate.opsForValue()
                        .set(String.format(GOTO_IS_NULL_SHORT_LINK_KEY, fullshortUri),
                                "-",
                                30,
                                TimeUnit.MINUTES);
                //失效的短链接也要重定向到找不到的页面
                ((HttpServletResponse) response).sendRedirect("/page/notfound");
                return;
            }
            //为了防止大量请求数据库，则第一个访问后加入到redis中
            long cacheValidTime = LinkUtil.getLinkCacheValidTime(selectOne.getValidDate());
            // 确保缓存时间不为负数或零
            if (cacheValidTime <= 0) {
                cacheValidTime = 1; // 最小有效时间
            }
            stringRedisTemplate.opsForValue().set(
                    String.format(GOTO_SHORT_LINK_KEY, fullshortUri),
                    selectOne.getOriginUrl(),
                    cacheValidTime,
                    TimeUnit.MILLISECONDS
            );
            //找到长链接进行返回
          //  shortLinkStats(fullshortUri, selectOne.getGid(), request, response);
            ShortLinkStatsRecordDTO statsRecord = buildLinkStatsRecordAndSetUser(fullshortUri, request, response);
            shortLinkStats(fullshortUri, selectOne.getGid(), statsRecord);
            ((HttpServletResponse) response).sendRedirect(selectOne.getOriginUrl());
        } finally {
            lock.unlock();
        }
    }

    /**
     * 批量创建短链接
     *
     * @param shortLinkBatchCreateReqDTO
     * @return
     */
    @Override
    //返回值上---先使用一个基础类型---再包一个类和记录数量

    public ShortLinkBatchCreateRespDTO batchAddShortLink(ShortLinkBatchCreateReqDTO shortLinkBatchCreateReqDTO) {
        List<String> originUrls = shortLinkBatchCreateReqDTO.getOriginUrls();
        List<String> describes = shortLinkBatchCreateReqDTO.getDescribes();
        ArrayList<ShortLinkBaseInfoRespDTO> shortLinkBaseInfoRespDTOS = new ArrayList<>();
        if (originUrls == null || originUrls.size() == 0) {
            return ShortLinkBatchCreateRespDTO.builder()
                    .total(0)
                    .baseLinkInfos(shortLinkBaseInfoRespDTOS)
                    .build();
        }
        for (int i = 0; i < originUrls.size(); i++) {
            //封装为ShortLinkCreateReqDTO---方便直接调用单一创建的impl方法
            ShortLinkCreateReqDTO creatbean = BeanUtil.toBean(shortLinkBatchCreateReqDTO, ShortLinkCreateReqDTO.class);
            creatbean.setOriginUrl(originUrls.get(i));
            creatbean.setDescribe(describes.get(i));
            try {
                //进行新增----采用的单条新增策略---批量只是缓解了网络压力--对性能没有提升
                ShortLinkCreateRespDTO shortLinkCreateRespDTO = addShortLink(creatbean);
                //增加后获得新增的完整短链接
                ShortLinkBaseInfoRespDTO shortLinkBaseInfoRespDTO = ShortLinkBaseInfoRespDTO.builder()
                        .fullShortUrl(shortLinkCreateRespDTO.getFullShortUrl())
                        .originUrl(shortLinkCreateRespDTO.getOriginUrl())
                        .describe(creatbean.getDescribe())
                        .build();
                shortLinkBaseInfoRespDTOS.add(shortLinkBaseInfoRespDTO);
            } catch (Throwable ex) {
                log.error("批量创建短链接失败，原始参数：{}", originUrls.get(i));
            }
        }
        return ShortLinkBatchCreateRespDTO.builder()
                .baseLinkInfos(shortLinkBaseInfoRespDTOS)
                .total(originUrls.size())
                .build();
    }

    //监控方法，在短链接跳转的时候进行调用
    private ShortLinkStatsRecordDTO buildLinkStatsRecordAndSetUser(String fullShortUrl, ServletRequest request, ServletResponse response) {      //监控统计的时候--要使用读锁(共享锁)
        Cookie[] cookies = ((HttpServletRequest) request).getCookies();
        //使用线程安全的容器---在lambda表达式中局部变量是不允许修改的,所以只能用原子类
        AtomicBoolean uvFirstFlag = new AtomicBoolean(false);
        AtomicReference<String> uv = new AtomicReference<>();
        Runnable addResponseCookieTask = () -> {
            uv.set(UUID.fastUUID().toString());
            Cookie uvCookie = new Cookie("uv", uv.get());
            uvCookie.setMaxAge(60 * 60 * 24 * 30);
            uvCookie.setPath(StrUtil.sub(fullShortUrl, fullShortUrl.indexOf("/"), fullShortUrl.length()));
            ((HttpServletResponse) response).addCookie(uvCookie);
            uvFirstFlag.set(Boolean.TRUE);
            stringRedisTemplate.opsForSet().add("short-link:stats:uv:" + fullShortUrl, uv.get());
        };
        if (ArrayUtil.isNotEmpty(cookies)) {
            Arrays.stream(cookies)
                    .filter(each -> Objects.equals(each.getName(), "uv"))
                    .findFirst()
                    .map(Cookie::getValue)
                    .ifPresentOrElse(each -> {
                        uv.set(each);
                        Long uvAdded = stringRedisTemplate.opsForSet().add("short-link:stats:uv:" + fullShortUrl, each);
                        uvFirstFlag.set(uvAdded != null && uvAdded > 0L);
                    }, addResponseCookieTask);
        } else {
            addResponseCookieTask.run();
        }
        String remoteAddr = LinkUtil.getActualIp(((HttpServletRequest) request));
        String os = LinkUtil.getOs(((HttpServletRequest) request));
        String browser = LinkUtil.getBrowser(((HttpServletRequest) request));
        String device = LinkUtil.getDevice(((HttpServletRequest) request));
        String network = LinkUtil.getNetwork(((HttpServletRequest) request));
        Long uipAdded = stringRedisTemplate.opsForSet().add("short-link:stats:uip:" + fullShortUrl, remoteAddr);
        boolean uipFirstFlag = uipAdded != null && uipAdded > 0L;
        return ShortLinkStatsRecordDTO.builder()
                .fullShortUrl(fullShortUrl)
                .uv(uv.get())
                .uvFirstFlag(uvFirstFlag.get())
                .uipFirstFlag(uipFirstFlag)
                .remoteAddr(remoteAddr)
                .os(os)
                .browser(browser)
                .device(device)
                .network(network)
                .build();

//        try {
//            AtomicReference<String> uv = new AtomicReference<>();
//            Runnable addResponseCookieTask = () -> {
//                //生成uuid做cookie---新增cookie
//                uv.set(UUID.fastUUID().toString());
//                Cookie uvcookie = new Cookie("uv", uv.get());
//                uvcookie.setMaxAge(60 * 60 * 24 * 30);//生成
//                uvcookie.setPath(StrUtil.sub(fullshortUri, fullshortUri.indexOf("/"), fullshortUri.length()));//设置cookie的使用路径
//                ((HttpServletResponse) response).addCookie(uvcookie);
//                uvFirstFlag.set(Boolean.TRUE);
//                stringRedisTemplate.opsForSet().add("short-link:stats:uv:" + fullshortUri, uv.get());
//            };
//
//            //判断是否有cookie
//            if (ArrayUtil.isNotEmpty(cookies)) {
//                Arrays.stream(cookies)
//                        .filter(each -> Objects.equals(each.getName(), "uv"))
//                        .findFirst()
//                        .map(Cookie::getValue)
//                        .ifPresentOrElse(
//                                each -> {
//                                    uv.set(each);//赋值uuid
//                                    // 修复核心问题1：先过滤空Cookie值
//                                    if (StrUtil.isBlank(each)) {
//                                        // 空值视为无有效Cookie，执行新增逻辑
//                                        addResponseCookieTask.run();
//                                        return;
//                                    }
//                                    // 修复核心问题2：找到有效uv Cookie，直接标记为非新UV（逻辑回归正常）
//                                    // 可选：保留Redis验证，仅处理极端异常场景（Redis中无该标识，视为新UV）
//                                    String uvRedisKey = "short-link:stats:uv:" + fullshortUri; // 修复潜在问题3：增加分隔符----重点
//                                    Long uvadd = null;
//                                    try {
//                                        uvadd = stringRedisTemplate.opsForSet().add(uvRedisKey, each);
//                                    } catch (Exception e) {
//                                        log.error("UV统计Redis操作失败，fullshortUri:{}, cookie值:{}", fullshortUri, each, e);
//                                    }
//                                    // 正常场景：找到有效Cookie，uvFirstFlag=false；异常场景（Redis无该值）：设为true
//                                    boolean isNewUv = uvadd != null && uvadd > 0;
//                                    uvFirstFlag.set(isNewUv);
//                                    // 打印日志，方便排查
//                                    log.info("找到uv Cookie，值：{}，Redis add结果：{}，是否为新UV：{}", each, uvadd, isNewUv);
//                                },
//                                addResponseCookieTask // 未找到uv Cookie，执行新增逻辑
//                        );
//            } else {
//                addResponseCookieTask.run();
//            }
//            //获取ip
//            String remoteAddr = request.getRemoteAddr();
//            Long uipAdded = stringRedisTemplate.opsForSet().add("short-link:stats:uip:" + fullshortUri, remoteAddr);
//            boolean uipFirstFlag = uipAdded != null && uipAdded > 0L;
//            if (gid == null) {
//                LambdaQueryWrapper<ShortLinkGotoDO> GotoWrapper = Wrappers.lambdaQuery(ShortLinkGotoDO.class)
//                        .eq(ShortLinkGotoDO::getFullShortUrl, fullshortUri);
//                //  System.out.println("打印出来的完整短链接为:"+fullshortUri);
//                //通过fullshortUri在goto表中进行查找
//                ShortLinkGotoDO shortLinkGotoDO = shortLinkGotoMapper.selectOne(GotoWrapper);
//
//                gid = shortLinkGotoDO.getGid();
//            }
//            //统计pv uv uip
//            LinkAccessStatsDO build = LinkAccessStatsDO.builder()
//                    .fullShortUrl(fullshortUri)
//                    .pv(1)
//                    .uv(uvFirstFlag.get() ? 1 : 0)
//                    .uip(uipFirstFlag ? 1 : 0)
//                    .date(new Date())
//                    .hour(DateUtil.hour(new Date(), true))
//                    .weekday(DateUtil.dayOfWeekEnum(new Date()).getIso8601Value())
//                    .gid(gid)
//                    .build();
//            linkAccessStatsMapper.insertLinkStats(build);
//            //统计地区访问
//            //创建map集合相当于设置参数
//            HashMap<String, Object> map = new HashMap<>();
//            map.put("key", statsLocalAmapkey);
//            map.put("ip", remoteAddr);
//            //使用hooltool进行发送请求---域名---参数
//            String s = HttpUtil.get(AMAP_REMOTE_URL, map);
//            //序列化
//            JSONObject jsonObject = JSON.parseObject(s);
//            String infoCode = jsonObject.getString("infocode");
//            LinkLocaleStatsDO linkLocaleStats;
//
//            if (StrUtil.isNotBlank(infoCode) && StrUtil.equals(infoCode, "10000")) {
//                // System.out.println("到招惹了");
//                //说明正确
//                String province = jsonObject.getString("province");
//                Boolean unknowFlag = StrUtil.equals(province, "[]");
//                //赋值语句用于保存地区信息在后边（日志）使用
//                String actualProvince;
//                String actualCity;
//                linkLocaleStats = LinkLocaleStatsDO.builder()
//                        .fullShortUrl(fullshortUri)
//                        .gid(gid)
//                        .date(new Date())
//                        .country("中国")
//                        .cnt(1)
//                        .province(actualProvince = unknowFlag ? "未知" : province)
//                        .city(actualCity = unknowFlag ? "未知" : jsonObject.getString("city"))
//                        .adcode(unknowFlag ? "未知" : jsonObject.getString("adcode"))
//                        .build();
//                linkLocaleStatsMapper.shortLinkLocaleState(linkLocaleStats);
//                //统计访问操作系统---通过请求头获取
//                String os = LinkUtil.getOs((HttpServletRequest) request);
//                LinkOsStatsDO linkosStatsDO = LinkOsStatsDO.builder()
//                        .fullShortUrl(fullshortUri)
//                        .gid(gid)
//                        .date(new Date())
//                        .cnt(1)
//                        .os(os)
//                        .build();
//                linkOsStatsMapper.shortLinkOsState(linkosStatsDO);
//
//                //统计访问的浏览器
//                String browser = LinkUtil.getBrowser((HttpServletRequest) request);
//                LinkBrowserStatsDO linkBrowserStatsDO = LinkBrowserStatsDO.builder()
//                        .fullShortUrl(fullshortUri)
//                        .gid(gid)
//                        .date(new Date())
//                        .cnt(1)
//                        .browser(browser)
//                        .build();
//                linkBrowserStatsMapper.shortLinkBrowserState(linkBrowserStatsDO);
//
//                //获取设备信息
//                String device = LinkUtil.getDevice((HttpServletRequest) request);
//                LinkDeviceStatsDO linkDeviceStatsDO = LinkDeviceStatsDO.builder()
//                        .cnt(1)
//                        .fullShortUrl(fullshortUri)
//                        .gid(gid)
//                        .date(new Date())
//                        .device(device)
//                        .build();
//                linkDeviceStatsMapper.shortLinkDeviceState(linkDeviceStatsDO);
////获取网络信息
//                String network = LinkUtil.getNetwork((HttpServletRequest) request);
//                LinkNetworkStatsDO networkStatsDO = LinkNetworkStatsDO.builder()
//                        .fullShortUrl(fullshortUri)
//                        .gid(gid)
//                        .date(new Date())
//                        .cnt(1)
//                        .network(network)
//                        .build();
//                linkNetworkStatsMapper.shortLinkNetworkState(networkStatsDO);
//                //监控日志
//                LinkAccessLogsDO linkAccessLogsDO = LinkAccessLogsDO.builder()
//                        .fullShortUrl(fullshortUri)
//                        .gid(gid)
//                        .network(network)
//                        .device(device)
//                        .locale("中国-" + actualProvince + "-" + actualCity)
//                        .user(uv.get())
//                        .ip(remoteAddr)
//                        .browser(browser)
//                        .os(os)
//                        .build();
//                linkAccessLogsMapper.insert(linkAccessLogsDO);
//                //实现短链接访问统计自增
//                baseMapper.increamStats(gid, fullshortUri, 1, uvFirstFlag.get() ? 1 : 0, uipFirstFlag ? 1 : 0);
//                //对每日访问进行统计增加
//                LinkStatsTodayDO todayDO = LinkStatsTodayDO.builder()
//                        .fullShortUrl(fullshortUri)
//                        .gid(gid)
//                        .date(new Date())
//                        .todayPv(1)
//                        .todayUv(uvFirstFlag.get() ? 1 : 0)
//                        .todayUip(uipFirstFlag ? 1 : 0)
//                        .build();
//                linkStatsTodayDOMapper.shortLinktoDayState(todayDO);
//            }
//
//        } catch (Exception e) {
//            log.error("短链接跳转统计异常", e);
//        }
    }

    public void shortLinkStats(String fullShortUrl, String gid, ShortLinkStatsRecordDTO statsRecord) {
        fullShortUrl = Optional.ofNullable(fullShortUrl).orElse(statsRecord.getFullShortUrl());
        RReadWriteLock readWriteLock = redissonClient.getReadWriteLock(String.format(LOCK_GID_UPDATE_KEY, fullShortUrl));
        RLock rLock = readWriteLock.readLock();
        if (!rLock.tryLock()) {
            delayShortLinkStatsProducer.send(statsRecord);
            return;
        }
        try {
            if (StrUtil.isBlank(gid)) {
                LambdaQueryWrapper<ShortLinkGotoDO> queryWrapper = Wrappers.lambdaQuery(ShortLinkGotoDO.class)
                        .eq(ShortLinkGotoDO::getFullShortUrl, fullShortUrl);
                ShortLinkGotoDO shortLinkGotoDO = shortLinkGotoMapper.selectOne(queryWrapper);
                gid = shortLinkGotoDO.getGid();
            }
            int hour = DateUtil.hour(new Date(), true);
            Week week = DateUtil.dayOfWeekEnum(new Date());
            int weekValue = week.getIso8601Value();
            LinkAccessStatsDO linkAccessStatsDO = LinkAccessStatsDO.builder()
                    .pv(1)
                    .uv(statsRecord.getUvFirstFlag() ? 1 : 0)
                    .uip(statsRecord.getUipFirstFlag() ? 1 : 0)
                    .hour(hour)
                    .weekday(weekValue)
                    .fullShortUrl(fullShortUrl)
                    .gid(gid)
                    .date(new Date())
                    .build();
            linkAccessStatsMapper.insertLinkStats(linkAccessStatsDO);
            Map<String, Object> localeParamMap = new HashMap<>();
            localeParamMap.put("key", statsLocaleAmapKey);
            localeParamMap.put("ip", statsRecord.getRemoteAddr());
            String localeResultStr = HttpUtil.get(AMAP_REMOTE_URL, localeParamMap);
            JSONObject localeResultObj = JSON.parseObject(localeResultStr);
            String infoCode = localeResultObj.getString("infocode");
            String actualProvince = "未知";
            String actualCity = "未知";
            if (StrUtil.isNotBlank(infoCode) && StrUtil.equals(infoCode, "10000")) {
                String province = localeResultObj.getString("province");
                boolean unknownFlag = StrUtil.equals(province, "[]");
                LinkLocaleStatsDO linkLocaleStatsDO = LinkLocaleStatsDO.builder()
                        .province(actualProvince = unknownFlag ? actualProvince : province)
                        .city(actualCity = unknownFlag ? actualCity : localeResultObj.getString("city"))
                        .adcode(unknownFlag ? "未知" : localeResultObj.getString("adcode"))
                        .cnt(1)
                        .fullShortUrl(fullShortUrl)
                        .country("中国")
                        .gid(gid)
                        .date(new Date())
                        .build();
                linkLocaleStatsMapper.shortLinkLocaleState(linkLocaleStatsDO);
            }
            LinkOsStatsDO linkOsStatsDO = LinkOsStatsDO.builder()
                    .os(statsRecord.getOs())
                    .cnt(1)
                    .gid(gid)
                    .fullShortUrl(fullShortUrl)
                    .date(new Date())
                    .build();
            linkOsStatsMapper.shortLinkOsState(linkOsStatsDO);
            LinkBrowserStatsDO linkBrowserStatsDO = LinkBrowserStatsDO.builder()
                    .browser(statsRecord.getBrowser())
                    .cnt(1)
                    .gid(gid)
                    .fullShortUrl(fullShortUrl)
                    .date(new Date())
                    .build();
            linkBrowserStatsMapper.shortLinkBrowserState(linkBrowserStatsDO);
            LinkDeviceStatsDO linkDeviceStatsDO = LinkDeviceStatsDO.builder()
                    .device(statsRecord.getDevice())
                    .cnt(1)
                    .gid(gid)
                    .fullShortUrl(fullShortUrl)
                    .date(new Date())
                    .build();
            linkDeviceStatsMapper.shortLinkDeviceState(linkDeviceStatsDO);
            LinkNetworkStatsDO linkNetworkStatsDO = LinkNetworkStatsDO.builder()
                    .network(statsRecord.getNetwork())
                    .cnt(1)
                    .gid(gid)
                    .fullShortUrl(fullShortUrl)
                    .date(new Date())
                    .build();
            linkNetworkStatsMapper.shortLinkNetworkState(linkNetworkStatsDO);
            LinkAccessLogsDO linkAccessLogsDO = LinkAccessLogsDO.builder()
                    .user(statsRecord.getUv())
                    .ip(statsRecord.getRemoteAddr())
                    .browser(statsRecord.getBrowser())
                    .os(statsRecord.getOs())
                    .network(statsRecord.getNetwork())
                    .device(statsRecord.getDevice())
                    .locale(StrUtil.join("-", "中国", actualProvince, actualCity))
                    .gid(gid)
                    .fullShortUrl(fullShortUrl)
                    .build();
            linkAccessLogsMapper.insert(linkAccessLogsDO);
            baseMapper.increamStats(gid, fullShortUrl, 1, statsRecord.getUvFirstFlag() ? 1 : 0, statsRecord.getUipFirstFlag() ? 1 : 0);
            LinkStatsTodayDO linkStatsTodayDO = LinkStatsTodayDO.builder()
                    .todayPv(1)
                    .todayUv(statsRecord.getUvFirstFlag() ? 1 : 0)
                    .todayUip(statsRecord.getUipFirstFlag() ? 1 : 0)
                    .gid(gid)
                    .fullShortUrl(fullShortUrl)
                    .date(new Date())
                    .build();
            linkStatsTodayDOMapper.shortLinktoDayState(linkStatsTodayDO);
        }catch (Throwable ex){
            log.error("短链接访问量统计异常", ex);
        }finally {
            rLock.unlock();
        }
    }

    /**
     * 创建短链接
     *
     * @param shortLinkCreateReqDTO
     * @return
     */
    @SneakyThrows
    public String generateSuffix(ShortLinkCreateReqDTO shortLinkCreateReqDTO) {
        String shorturi;
        int customGenerateCount = 0;
        String originUrl = shortLinkCreateReqDTO.getOriginUrl();//获取原连接
        while (true) {
            if (customGenerateCount > 10) {
                throw new ServiceException("短链接频繁生产,请稍后");
            }
            //通过hash
            shorturi = HashUtil.hashToBase62(originUrl + System.currentTimeMillis());//这个是有bug的   生成的62进制数是不会变的,所以加上时间进行生成
            if (!rBloomFilter.contains(createShortLinkDefaultDomain + '/' + shorturi)) {
                //domain使用的是默认的
                break;
            }
            customGenerateCount++;
        }
        return shorturi;
    }

    /**
     * 获取网站标识
     *
     * @param url
     * @return
     */
    private String getFavicon(String url) {
        try {
            URL targetUrl = new URL(url);
            HttpURLConnection connection = (HttpURLConnection) targetUrl.openConnection();
            connection.setConnectTimeout(3000); // 设置连接超时3秒
            connection.setReadTimeout(3000);    // 设置读取超时3秒
            connection.setInstanceFollowRedirects(false);
            connection.setRequestMethod("GET");
            connection.connect();
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_MOVED_PERM || responseCode == HttpURLConnection.HTTP_MOVED_TEMP) {
                String redirectUrl = connection.getHeaderField("Location");
                if (redirectUrl != null) {
                    URL newUrl = new URL(redirectUrl);
                    connection = (HttpURLConnection) newUrl.openConnection();
                    connection.setConnectTimeout(3000);
                    connection.setReadTimeout(3000);
                    connection.setRequestMethod("GET");
                    connection.connect();
                    responseCode = connection.getResponseCode();
                }
            }
            if (responseCode == HttpURLConnection.HTTP_OK) {
                Document document = Jsoup.connect(url).timeout(3000).get();
                Element faviconLink = document.select("link[rel~=(?i)^(shortcut )?icon]").first();
                if (faviconLink != null) {
                    return faviconLink.attr("abs:href");
                }
            }
        } catch (Exception e) {
            // 获取favicon失败不影响主流程，记录日志后返回null
            log.warn("获取网站favicon失败, url: {}, 错误信息: {}", url, e.getMessage());
        }
        return null;
    }
}
