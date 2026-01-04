package com.nageoffer.shortlink.project.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.nageoffer.shortlink.project.dao.entity.*;
import com.nageoffer.shortlink.project.dao.mapper.*;
import com.nageoffer.shortlink.project.dto.req.ShortLinkGroupStatsAccessRecordReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkGroupStatsReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsAccessRecordReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsReqDTO;
import com.nageoffer.shortlink.project.dto.resp.*;
import com.nageoffer.shortlink.project.service.ShortLinkStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @Date 2025/12/31 15:59
 * @Author 唐晓聪
 */
@Service
@RequiredArgsConstructor
public class ShortLinkStatsServiceImpl implements ShortLinkStatsService {

    private final LinkAccessStatsMapper linkAccessStatsMapper;
    private final LinkLocaleStatsMapper linkLocaleStatsMapper;
    private final LinkAccessLogsMapper linkAccessLogsMapper;
    private final LinkBrowserStatsMapper linkBrowserStatsMapper;
    private final LinkOsStatsMapper linkOsStatsMapper;
    private final LinkDeviceStatsMapper linkDeviceStatsMapper;
    private final LinkNetworkStatsMapper linkNetworkStatsMapper;
    /**
     * 获取单个短链接监控数据----集成
     *
     * @param requestParam 获取短链接监控数据入参
     * @return
     */
    public ShortLinkStatsRespDTO oneShortLinkStats(ShortLinkStatsReqDTO requestParam) {

        List<ShortLinkStatsAccessDailyRespDTO> shortLinkStatsAccessDailyRespDTOS = linkAccessStatsMapper.listStatsByShortLink(requestParam);
        if (CollUtil.isEmpty(shortLinkStatsAccessDailyRespDTOS)) {
            return null;
        }
//统计某个短链接的pv、uv、uip
        LinkAccessStatsDO pvuvuipstats = linkAccessLogsMapper.findPvUvUipStatsByShortLink(requestParam);
        /**
         * 基础数据封装---ShortLinkStatsAccessDailyRespDTO
         * 封装的是从开始时间到结束时间之间的每天的信息---返回的是List集合
         */
        List<ShortLinkStatsAccessDailyRespDTO> shortLinkStatsAccessDailyRespDTOs = linkAccessStatsMapper.listStatsByShortLink(requestParam);
        /**
         * 查询地区信息
         */
        //使用基础DO进行接收---使用回应DO是不可的----返回的是需要处理的数据----计算占比和统计数据
        ArrayList<ShortLinkStatsLocaleCNRespDTO> shortLinkStatsLocaleCNRespDTOS = new ArrayList<>();
        List<LinkLocaleStatsDO> listedLocaleByShortLink = linkLocaleStatsMapper.listLocaleByShortLink(requestParam);
        //计算出总数,为后边计算比例
        int sum = listedLocaleByShortLink.stream().mapToInt(LinkLocaleStatsDO::getCnt).sum();
        listedLocaleByShortLink.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sum;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            shortLinkStatsLocaleCNRespDTOS.add(new ShortLinkStatsLocaleCNRespDTO(item.getCnt(), item.getCountry(), actualRatio));
        });
        //地区信息获取完毕
        //小时分布---在期限内部,所有的小时分布
        List hours = new ArrayList<Integer>();
        List<LinkAccessStatsDO> listHourStatsByShortLink = linkAccessStatsMapper.listHourStatsByShortLink(requestParam);
        for (int i = 0; i < 24; i++) {
            AtomicInteger hour = new AtomicInteger(i);
            Integer hourCnt = listHourStatsByShortLink.stream()
                    .filter(item -> Objects.equals(item.getHour(), hour.get()))
                    .findFirst()
                    .map(LinkAccessStatsDO::getPv)
                    .orElse(0);
            hours.add(hourCnt);
        }
        //高频访问IP详情----要的数据是IP和次数
        List<ShortLinkStatsTopIpRespDTO> topIpStats = linkAccessLogsMapper.listTopIpByShortLink(requestParam);
        //一周访问情况
        List<LinkAccessStatsDO> listWeekdayStatsByShortLink = linkAccessStatsMapper.listWeekdayStatsByShortLink(requestParam);
        ArrayList<Integer> weekdayStats = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            AtomicInteger weekday = new AtomicInteger(i);
            Integer week = listWeekdayStatsByShortLink.stream()
                    .filter(item -> Objects.equals(item.getWeekday(), weekday.get()))
                    .findFirst()
                    .map(LinkAccessStatsDO::getPv)
                    .orElse(0);
            weekdayStats.add(week);
        }
        // 浏览器访问详情
        List<LinkBrowserStatsDO> listBrowserStatsByShortLink = linkBrowserStatsMapper.listBrowserStatsByShortLink(requestParam);
        ArrayList<ShortLinkStatsBrowserRespDTO> shortLinkStatsBrowserRespDTOS = new ArrayList<>();
        int sumbrow = listBrowserStatsByShortLink.stream().mapToInt(LinkBrowserStatsDO::getCnt).sum();
        listBrowserStatsByShortLink.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sumbrow;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            ShortLinkStatsBrowserRespDTO build = ShortLinkStatsBrowserRespDTO.builder()
                    .cnt(item.getCnt())
                    .browser(item.getBrowser())
                    .ratio(actualRatio)
                    .build();
            shortLinkStatsBrowserRespDTOS.add(build);
        });
        // 操作系统访问详情
        List<LinkOsStatsDO> listOsStatsByShortLink = linkOsStatsMapper.listOsStatsByShortLink(requestParam);
        ArrayList<ShortLinkStatsOsRespDTO> shortLinkStatsOsRespDTOS = new ArrayList<>();
        int sumos = listOsStatsByShortLink.stream().mapToInt(LinkOsStatsDO::getCnt).sum();
        listOsStatsByShortLink.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sumos;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            ShortLinkStatsOsRespDTO build = ShortLinkStatsOsRespDTO.builder()
                    .cnt(item.getCnt())
                    .os(item.getOs())
                    .ratio(actualRatio)
                    .build();
            shortLinkStatsOsRespDTOS.add(build);
        });
        // 访客访问类型详情
        List<ShortLinkStatsUvRespDTO> uvTypeStats = new ArrayList<>();
        HashMap<String, Object> findUvTypeByShortLink = linkAccessLogsMapper.findUvTypeCntByShortLink(requestParam);
        int oldUserCnt = Integer.parseInt(findUvTypeByShortLink.get("oldUserCnt").toString());
        int newUserCnt = Integer.parseInt(findUvTypeByShortLink.get("newUserCnt").toString());
        int uvSum = oldUserCnt + newUserCnt;
        double oldRatio = (double) oldUserCnt / uvSum;
        double actualOldRatio = Math.round(oldRatio * 100.0) / 100.0;
        double newRatio = (double) newUserCnt / uvSum;
        double actualNewRatio = Math.round(newRatio * 100.0) / 100.0;
        ShortLinkStatsUvRespDTO newUvRespDTO = ShortLinkStatsUvRespDTO.builder()
                .uvType("newUser")
                .cnt(newUserCnt)
                .ratio(actualNewRatio)
                .build();
        uvTypeStats.add(newUvRespDTO);
        ShortLinkStatsUvRespDTO oldUvRespDTO = ShortLinkStatsUvRespDTO.builder()
                .uvType("oldUser")
                .cnt(oldUserCnt)
                .ratio(actualOldRatio)
                .build();
        uvTypeStats.add(oldUvRespDTO);
        // 访问设备类型详情
        List<LinkDeviceStatsDO> listDeviceStatsByShortLink = linkDeviceStatsMapper.listDeviceStatsByShortLink(requestParam);
        ArrayList<ShortLinkStatsDeviceRespDTO> deviceStats = new ArrayList<>();
        int sumdev = listDeviceStatsByShortLink.stream().mapToInt(LinkDeviceStatsDO::getCnt).sum();
        listDeviceStatsByShortLink.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sumdev;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            ShortLinkStatsDeviceRespDTO build = ShortLinkStatsDeviceRespDTO.builder()
                    .cnt(item.getCnt())
                    .device(item.getDevice())
                    .ratio(actualRatio)
                    .build();
            deviceStats.add(build);
        });
        // 访问网络类型详情
        List<LinkNetworkStatsDO> linkNetworkStatsDOS = linkNetworkStatsMapper.listNetworkStatsByShortLink(requestParam);
        int sumNetwork = linkNetworkStatsDOS.stream().mapToInt(LinkNetworkStatsDO::getCnt).sum();
        ArrayList<ShortLinkStatsNetworkRespDTO> networks = new ArrayList<>();
        linkNetworkStatsDOS.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sumNetwork;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            ShortLinkStatsNetworkRespDTO build = ShortLinkStatsNetworkRespDTO.builder()
                    .cnt(item.getCnt())
                    .network(item.getNetwork())
                    .ratio(actualRatio)
                    .build();
            networks.add(build);
        });
        //全部封装完毕
        return ShortLinkStatsRespDTO.builder()
                .pv(pvuvuipstats.getPv())
                .uv(pvuvuipstats.getUv())
                .uip(pvuvuipstats.getUip())
                .daily(shortLinkStatsAccessDailyRespDTOs)
                .localeCnStats(shortLinkStatsLocaleCNRespDTOS)
                .hourStats(hours)
                .topIpStats(topIpStats)
                .weekdayStats(weekdayStats)
                .browserStats(shortLinkStatsBrowserRespDTOS)
                .osStats(shortLinkStatsOsRespDTOS)
                .uvTypeStats(uvTypeStats)
                .deviceStats(deviceStats)
                .networkStats(networks)
                .build();
    }

    @Override
    /**
     * 访问单个短链接指定时间内访问记录监控数据
     * @param requestParam
     * @return
     */
    public IPage<ShortLinkStatsAccessRecordRespDTO> shortLinkStatsAccessRecord(ShortLinkStatsAccessRecordReqDTO requestParam) {
        //设置查询条件
        LambdaQueryWrapper<LinkAccessLogsDO> queryWrapper = Wrappers.lambdaQuery(LinkAccessLogsDO.class)
                .eq(LinkAccessLogsDO::getFullShortUrl, requestParam.getFullShortUrl())
                .eq(LinkAccessLogsDO::getGid, requestParam.getGid())
                .between(LinkAccessLogsDO::getCreateTime, requestParam.getStartDate(), requestParam.getEndDate())
                .eq(LinkAccessLogsDO::getDelFlag, 0)
                .orderByDesc(LinkAccessLogsDO::getCreateTime);

        //查询符合参数的分页信息
       IPage<LinkAccessLogsDO> linkAccessLogsDOIPage = linkAccessLogsMapper.selectPage(requestParam, queryWrapper);
       IPage<ShortLinkStatsAccessRecordRespDTO> actualResult = linkAccessLogsDOIPage.convert(each -> BeanUtil.toBean(each, ShortLinkStatsAccessRecordRespDTO.class));
      //获取所有用户列表
       List<String> userAccessLogsList = actualResult.getRecords().stream().map(ShortLinkStatsAccessRecordRespDTO::getUser).toList();
        if (CollectionUtil.isEmpty(userAccessLogsList)) {
            return actualResult;
        }
       List<Map<String,Object>> uvTypeList = linkAccessLogsMapper.selectUvTypeByUsers(
               requestParam.getGid(),
               requestParam.getFullShortUrl(),
               requestParam.getStartDate() ,
               requestParam.getEndDate(),
               userAccessLogsList);
        actualResult.getRecords().forEach(each->{
            String uvType = uvTypeList.stream()
                            .filter(item -> Objects.equals(each.getUser(), item.get("user")))
                            .findFirst()
                            .map(item -> item.get("uvType"))
                            .map(Object::toString)
                            .orElse("旧访客");
            each.setUvType(uvType);
                }
        );
        return actualResult;
    }


    /**
     * 查询分组内部的短链接指定时间内监控数据---传的参数是不同的---
     */
    @Override
    public ShortLinkStatsRespDTO groupShortLinkStats(ShortLinkGroupStatsReqDTO requestParam) {
        List<ShortLinkStatsAccessDailyRespDTO> shortLinkStatsAccessDailyRespDTOS = linkAccessStatsMapper.listGroupStatsByShortLink(requestParam);
        if (CollUtil.isEmpty(shortLinkStatsAccessDailyRespDTOS)) {
            return null;
        }
//统计某个短链接的pv、uv、uip
        LinkAccessStatsDO pvuvuipstats = linkAccessLogsMapper.findGroupPvUvUipStatsByShortLink(requestParam);
        /**
         * 基础数据封装---ShortLinkStatsAccessDailyRespDTO
         * 封装的是从开始时间到结束时间之间的每天的信息---返回的是List集合
         */
        List<ShortLinkStatsAccessDailyRespDTO> shortLinkStatsAccessDailyRespDTOs = linkAccessStatsMapper.listGroupStatsByShortLink(requestParam);
        /**
         * 查询地区信息
         */
        //使用基础DO进行接收---使用回应DO是不可的----返回的是需要处理的数据----计算占比和统计数据
        ArrayList<ShortLinkStatsLocaleCNRespDTO> shortLinkStatsLocaleCNRespDTOS = new ArrayList<>();
        List<LinkLocaleStatsDO> listedLocaleByShortLink = linkLocaleStatsMapper.listGroupLocaleByShortLink(requestParam);
        //计算出总数,为后边计算比例
        int sum = listedLocaleByShortLink.stream().mapToInt(LinkLocaleStatsDO::getCnt).sum();
        listedLocaleByShortLink.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sum;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            shortLinkStatsLocaleCNRespDTOS.add(new ShortLinkStatsLocaleCNRespDTO(item.getCnt(), item.getCountry(), actualRatio));
        });
        //地区信息获取完毕
        //小时分布---在期限内部,所有的小时分布
        List hours = new ArrayList<Integer>();
        List<LinkAccessStatsDO> listHourStatsByShortLink = linkAccessStatsMapper.listGroupHourStatsByShortLink(requestParam);
        for (int i = 0; i < 24; i++) {
            AtomicInteger hour = new AtomicInteger(i);
            Integer hourCnt = listHourStatsByShortLink.stream()
                    .filter(item -> Objects.equals(item.getHour(), hour.get()))
                    .findFirst()
                    .map(LinkAccessStatsDO::getPv)
                    .orElse(0);
            hours.add(hourCnt);
        }
        //高频访问IP详情----要的数据是IP和次数
        List<ShortLinkStatsTopIpRespDTO> topIpStats = linkAccessLogsMapper.listTopGroupIpByShortLink(requestParam);
        //一周访问情况
        List<LinkAccessStatsDO> listWeekdayStatsByShortLink = linkAccessStatsMapper.listWeekdayStatsByGroup(requestParam);
        ArrayList<Integer> weekdayStats = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            AtomicInteger weekday = new AtomicInteger(i);
            Integer week = listWeekdayStatsByShortLink.stream()
                    .filter(item -> Objects.equals(item.getWeekday(), weekday.get()))
                    .findFirst()
                    .map(LinkAccessStatsDO::getPv)
                    .orElse(0);
            weekdayStats.add(week);
        }
        // 浏览器访问详情
        List<LinkBrowserStatsDO> listBrowserStatsByShortLink = linkBrowserStatsMapper.listBrowserStatsByGroup(requestParam);
        ArrayList<ShortLinkStatsBrowserRespDTO> shortLinkStatsBrowserRespDTOS = new ArrayList<>();
        int sumbrow = listBrowserStatsByShortLink.stream().mapToInt(LinkBrowserStatsDO::getCnt).sum();
        listBrowserStatsByShortLink.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sumbrow;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            ShortLinkStatsBrowserRespDTO build = ShortLinkStatsBrowserRespDTO.builder()
                    .cnt(item.getCnt())
                    .browser(item.getBrowser())
                    .ratio(actualRatio)
                    .build();
            shortLinkStatsBrowserRespDTOS.add(build);
        });
        // 操作系统访问详情
        List<LinkOsStatsDO> listOsStatsByShortLink = linkOsStatsMapper.listOsStatsByGroup(requestParam);
        ArrayList<ShortLinkStatsOsRespDTO> shortLinkStatsOsRespDTOS = new ArrayList<>();
        int sumos = listOsStatsByShortLink.stream().mapToInt(LinkOsStatsDO::getCnt).sum();
        listOsStatsByShortLink.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sumos;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            ShortLinkStatsOsRespDTO build = ShortLinkStatsOsRespDTO.builder()
                    .cnt(item.getCnt())
                    .os(item.getOs())
                    .ratio(actualRatio)
                    .build();
            shortLinkStatsOsRespDTOS.add(build);
        });
        // 访客访问类型数量详情
        List<ShortLinkStatsUvRespDTO> uvTypeStats = new ArrayList<>();
        HashMap<String, Object> findUvTypeByShortLink = linkAccessLogsMapper.findUvTypeCntByGroup(requestParam);
        int oldUserCnt = Integer.parseInt(findUvTypeByShortLink.get("oldUserCnt").toString());
        int newUserCnt = Integer.parseInt(findUvTypeByShortLink.get("newUserCnt").toString());
        int uvSum = oldUserCnt + newUserCnt;
        double oldRatio = (double) oldUserCnt / uvSum;
        double actualOldRatio = Math.round(oldRatio * 100.0) / 100.0;
        double newRatio = (double) newUserCnt / uvSum;
        double actualNewRatio = Math.round(newRatio * 100.0) / 100.0;
        ShortLinkStatsUvRespDTO newUvRespDTO = ShortLinkStatsUvRespDTO.builder()
                .uvType("newUser")
                .cnt(newUserCnt)
                .ratio(actualNewRatio)
                .build();
        uvTypeStats.add(newUvRespDTO);
        ShortLinkStatsUvRespDTO oldUvRespDTO = ShortLinkStatsUvRespDTO.builder()
                .uvType("oldUser")
                .cnt(oldUserCnt)
                .ratio(actualOldRatio)
                .build();
        uvTypeStats.add(oldUvRespDTO);
        // 访问设备类型详情
        List<LinkDeviceStatsDO> listDeviceStatsByShortLink = linkDeviceStatsMapper.listDeviceStatsByGroup(requestParam);
        ArrayList<ShortLinkStatsDeviceRespDTO> deviceStats = new ArrayList<>();
        int sumdev = listDeviceStatsByShortLink.stream().mapToInt(LinkDeviceStatsDO::getCnt).sum();
        listDeviceStatsByShortLink.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sumdev;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            ShortLinkStatsDeviceRespDTO build = ShortLinkStatsDeviceRespDTO.builder()
                    .cnt(item.getCnt())
                    .device(item.getDevice())
                    .ratio(actualRatio)
                    .build();
            deviceStats.add(build);
        });
        // 访问网络类型详情
        List<LinkNetworkStatsDO> linkNetworkStatsDOS= linkNetworkStatsMapper.listNetworkStatsByGroup(requestParam);
        int sumNetwork = linkNetworkStatsDOS.stream().mapToInt(LinkNetworkStatsDO::getCnt).sum();
        ArrayList<ShortLinkStatsNetworkRespDTO> networks = new ArrayList<>();
        linkNetworkStatsDOS.stream().forEach(item -> {
            double ratio = (double) item.getCnt() / sumNetwork;
            double actualRatio = Math.round(ratio * 100.0) / 100.0;
            ShortLinkStatsNetworkRespDTO build = ShortLinkStatsNetworkRespDTO.builder()
                    .cnt(item.getCnt())
                    .network(item.getNetwork())
                    .ratio(actualRatio)
                    .build();
            networks.add(build);
        });
        //全部封装完毕
        return   ShortLinkStatsRespDTO.builder()
                .pv(pvuvuipstats.getPv())
                .uv(pvuvuipstats.getUv())
                .uip(pvuvuipstats.getUip())
                .daily(shortLinkStatsAccessDailyRespDTOs)
                .localeCnStats(shortLinkStatsLocaleCNRespDTOS)
                .hourStats(hours)
                .topIpStats(topIpStats)
                .weekdayStats(weekdayStats)
                .browserStats(shortLinkStatsBrowserRespDTOS)
                .osStats(shortLinkStatsOsRespDTOS)
                .uvTypeStats(uvTypeStats)
                .deviceStats(deviceStats)
                .networkStats(networks)
                .build();
    }
    /**
     * 访问分组指定时间内访问记录监控数据
     * @param requestParam
     * @return
     */
    @Override
    public IPage<ShortLinkStatsAccessRecordRespDTO> shortLinkGroupStatsAccessRecord(ShortLinkGroupStatsAccessRecordReqDTO requestParam) {
            //设置查询条件
            LambdaQueryWrapper<LinkAccessLogsDO> queryWrapper = Wrappers.lambdaQuery(LinkAccessLogsDO.class)
                    .eq(LinkAccessLogsDO::getGid, requestParam.getGid())
                    .between(LinkAccessLogsDO::getCreateTime, requestParam.getStartDate(), requestParam.getEndDate())
                    .eq(LinkAccessLogsDO::getDelFlag, 0)
                    .orderByDesc(LinkAccessLogsDO::getCreateTime);

            //查询符合参数的分页信息
            IPage<LinkAccessLogsDO> linkAccessLogsDOIPage = linkAccessLogsMapper.selectPage(requestParam, queryWrapper);
            IPage<ShortLinkStatsAccessRecordRespDTO> actualResult = linkAccessLogsDOIPage.convert(each -> BeanUtil.toBean(each, ShortLinkStatsAccessRecordRespDTO.class));
            //获取所有用户列表
            List<String> userAccessLogsList = actualResult.getRecords().stream().map(ShortLinkStatsAccessRecordRespDTO::getUser).toList();
            if (CollectionUtil.isEmpty(userAccessLogsList)) {
                return actualResult;
            }
            List<Map<String,Object>> uvTypeList = linkAccessLogsMapper.selectGroupUvTypeByUsers(
                    requestParam.getGid(),
                    requestParam.getStartDate() ,
                    requestParam.getEndDate(),
                    userAccessLogsList
            );
            actualResult.getRecords().forEach(each->{
                        String uvType = uvTypeList.stream()
                                .filter(item -> Objects.equals(each.getUser(), item.get("user")))
                                .findFirst()
                                .map(item -> item.get("uvType"))
                                .map(Object::toString)
                                .orElse("旧访客");
                        each.setUvType(uvType);
                    }
            );
            return actualResult;
    }

}
