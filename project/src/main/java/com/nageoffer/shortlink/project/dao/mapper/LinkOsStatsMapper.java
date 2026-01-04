package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nageoffer.shortlink.project.dao.entity.LinkOsStatsDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkGroupStatsReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsReqDTO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Date 2025/12/30 12:50
 * @Author 唐晓聪
 * 操作系统统计访问持久层接口
 */
@Mapper
public interface LinkOsStatsMapper extends BaseMapper<LinkOsStatsDO> {
    /**
     * 记录地区访问监控数据
     * @param linkOsStats
     */
    @Insert("INSERT INTO t_link_os_stats ( full_short_url, gid, date, cnt, os,create_time, update_time, del_flag )" +
            "VALUES" +
            "(#{linkOsStats.fullShortUrl}, #{linkOsStats.gid}, #{linkOsStats.date}, #{linkOsStats.cnt},#{linkOsStats.os} ,NOW(),NOW(),0) " +
            "ON DUPLICATE KEY UPDATE cnt = cnt + #{linkOsStats.cnt};")
    void shortLinkOsState(@Param("linkOsStats") LinkOsStatsDO linkOsStats);

    /**
     * 获取访问单个短链接的操作系统统计数据
     * @param requestParam
     * @return
     */
    @Select("select sum(cnt) as cnt,os from t_link_os_stats" +
            " where full_short_url=#{param.fullShortUrl} and gid=#{param.gid} and " +
            "create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY" +
            " group by full_short_url,gid,os")
    List<LinkOsStatsDO> listOsStatsByShortLink(@Param("param")ShortLinkStatsReqDTO requestParam);


    /**
     * 获取访问分组的操作系统统计数据
     * @param requestParam
     * @return
     */
    @Select("select sum(cnt) as cnt,os from t_link_os_stats" +
            " where gid=#{param.gid} and " +
            "create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY" +
            " group by gid,os")
    List<LinkOsStatsDO> listOsStatsByGroup(@Param("param") ShortLinkGroupStatsReqDTO requestParam);
}
