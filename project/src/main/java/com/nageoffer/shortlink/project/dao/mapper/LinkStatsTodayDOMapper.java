package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nageoffer.shortlink.project.dao.entity.LinkStatsTodayDO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Date 2026/1/3 22:31
 * @Author 唐晓聪
 * 短链接今日统计持久层
 */
@Mapper
public interface LinkStatsTodayDOMapper extends BaseMapper<LinkStatsTodayDO> {
    /**
     * 记录  每日访问  监控数据
     * @param linkStatsTodayDO
     */
    @Insert("INSERT INTO t_link_stats_today ( full_short_url, gid, date,today_pv,today_uv,today_uip,create_time, update_time, del_flag )" +
            "VALUES" +
            "(#{linktoDayStats.fullShortUrl}, #{linktoDayStats.gid}, #{linktoDayStats.date},#{linktoDayStats.todayPv},#{linktoDayStats.todayUv},#{linktoDayStats.todayUip} ,NOW(),NOW(),0) " +
            "ON DUPLICATE KEY UPDATE today_pv=today_pv + #{linktoDayStats.todayPv},today_uv=today_uv + #{linktoDayStats.todayUv},today_uip=today_uip + #{linktoDayStats.todayUip};")
    void shortLinktoDayState(@Param("linktoDayStats") LinkStatsTodayDO linkStatsTodayDO);

}
