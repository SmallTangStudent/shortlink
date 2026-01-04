package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nageoffer.shortlink.project.dao.entity.LinkBrowserStatsDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkGroupStatsReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsReqDTO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Date 2025/12/30 14:39
 * @Author 唐晓聪
 * 浏览器访问持久层
 */
@Mapper
public interface LinkBrowserStatsMapper extends BaseMapper<LinkBrowserStatsDO> {
    /**
     * 记录浏览器访问监控数据
     */
    @Insert("INSERT INTO t_link_browser_stats (full_short_url, gid, date, cnt, browser, create_time, update_time, del_flag) " +
            "VALUES( #{linkBrowserStats.fullShortUrl}, #{linkBrowserStats.gid}, #{linkBrowserStats.date}, #{linkBrowserStats.cnt}, #{linkBrowserStats.browser}, NOW(), NOW(), 0) " +
            "ON DUPLICATE KEY UPDATE cnt = cnt +  #{linkBrowserStats.cnt};")
    void shortLinkBrowserState(@Param("linkBrowserStats") LinkBrowserStatsDO linkBrowserStatsDO);

    /**
     * 获取单个短链接的浏览器访问数据
     * @param requestParam
     * @return
     */
    @Select("select sum(cnt) as cnt ,browser from t_link_browser_stats" +
            " where full_short_url=#{param.fullShortUrl} and gid=#{param.gid} and " +
            "create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY" +
            " group by full_short_url,gid,browser ")
    List<LinkBrowserStatsDO> listBrowserStatsByShortLink(@Param("param")ShortLinkStatsReqDTO requestParam);

    /**
     * 获取分组的浏览器访问数据
     * @param requestParam
     * @return
     */
    @Select("select sum(cnt) as cnt ,browser from t_link_browser_stats" +
            " where gid=#{param.gid} and " +
            "create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY" +
            " group by gid,browser ")
    List<LinkBrowserStatsDO> listBrowserStatsByGroup(@Param("param") ShortLinkGroupStatsReqDTO requestParam);




}
