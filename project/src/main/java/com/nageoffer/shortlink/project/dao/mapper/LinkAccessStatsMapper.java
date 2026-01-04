package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nageoffer.shortlink.project.dao.entity.LinkAccessStatsDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkGroupStatsReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsReqDTO;
import com.nageoffer.shortlink.project.dto.resp.ShortLinkStatsAccessDailyRespDTO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Date 2025/12/22 17:35
 * @Author 唐晓聪
 */
@Mapper
public interface LinkAccessStatsMapper extends BaseMapper<LinkAccessStatsDO> {
    @Insert("INSERT INTO t_link_access_stats ( full_short_url, gid, date, pv, uv, uip, HOUR, weekday, create_time, update_time, del_flag )" +
            "VALUES" +
            "(#{fullShortUrl}, #{gid}, #{date}, #{pv}, #{uv}, #{uip}, #{hour}, #{weekday}, NOW(), NOW(), 0 ) ON DUPLICATE KEY UPDATE pv = pv + #{pv}," +
            "uv = uv + #{uv}," +
            "uip = uip + #{uip}; ")
    void insertLinkStats(LinkAccessStatsDO linkAccessStatsDO);

    /**
     * 获取单个短链接的基础访问数据
     *
     * @param requestParam
     * @return
     */
    @Select("select date,sum(pv) as pv,sum(uv) as uv,sum(uip) as uip " +
            "from t_link_access_stats" +
            " where  full_short_url=#{param.fullShortUrl} and gid=#{param.gid} and " +
            "date between #{param.startDate} and #{param.endDate} " +
            "group by full_short_url,gid,date;")
    List<ShortLinkStatsAccessDailyRespDTO> listStatsByShortLink(@Param("param") ShortLinkStatsReqDTO requestParam);

    /**
     * 获取分组的基础访问数据
     *
     * @param requestParam
     * @return
     */
    @Select("select date,sum(pv) as pv,sum(uv) as uv,sum(uip) as uip " +
            "from t_link_access_stats" +
            " where gid=#{param.gid} and " +
            "date between #{param.startDate} and #{param.endDate} " +
            "group by gid,date ;")
    List<ShortLinkStatsAccessDailyRespDTO> listGroupStatsByShortLink(@Param("param") ShortLinkGroupStatsReqDTO requestParam);

    /**
     * 获取单个短链接小时级访问数据
     * @param requestParam
     * @return
     */
    @Select("select hour,sum(pv) as pv from t_link_access_stats " +
        "where full_short_url=#{param.fullShortUrl} and gid=#{param.gid} and " +
        "date between #{param.startDate} and #{param.endDate}" +
        "group by full_short_url,gid,hour")
    List<LinkAccessStatsDO> listHourStatsByShortLink(@Param("param")ShortLinkStatsReqDTO requestParam);
    /**
     * 获取分组的小时级访问数据
     * @param requestParam
     * @return
     */
    @Select("select hour,sum(pv) as pv from t_link_access_stats " +
            "where gid=#{param.gid} and " +
            "date between #{param.startDate} and #{param.endDate}" +
            "group by gid,hour")
    List<LinkAccessStatsDO> listGroupHourStatsByShortLink(@Param("param")ShortLinkGroupStatsReqDTO requestParam);

    /**
     * 单个短链接一周访问情况
     * @param requestParam
     * @return
     */
    @Select("select weekday,sum(pv) as pv from t_link_access_stats" +
        " where full_short_url=#{param.fullShortUrl} and gid=#{param.gid} and " +
        "date between #{param.startDate} and #{param.endDate}" +
        "group by full_short_url,gid,weekday")
    List<LinkAccessStatsDO> listWeekdayStatsByShortLink(@Param("param")ShortLinkStatsReqDTO requestParam);


    /**
     * 单个短链接一周访问情况
     * @param requestParam
     * @return
     */
    @Select("select weekday,sum(pv) as pv from t_link_access_stats" +
            " where gid=#{param.gid} and " +
            "date between #{param.startDate} and #{param.endDate}" +
            "group by gid,weekday")
    List<LinkAccessStatsDO> listWeekdayStatsByGroup(@Param("param")ShortLinkGroupStatsReqDTO requestParam);
}
