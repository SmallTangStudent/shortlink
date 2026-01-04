package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nageoffer.shortlink.project.dao.entity.LinkLocaleStatsDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkGroupStatsReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsReqDTO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Date 2025/12/29 11:20
 * @Author 唐晓聪
 * 地区统计访问持久层
 */
@Mapper
public interface LinkLocaleStatsMapper extends BaseMapper<LinkLocaleStatsDO> {
    /**
     * 记录地区访问监控数据
     * @param linkLocaleStats
     */
    @Insert("INSERT INTO t_link_locale_stats ( full_short_url, gid, date, cnt, country,province,city,adcode,create_time, update_time, del_flag )" +
            "VALUES" +
            "(#{linkLocaleStats.fullShortUrl}, #{linkLocaleStats.gid}, #{linkLocaleStats.date}, #{linkLocaleStats.cnt} ,#{linkLocaleStats.country} ,#{linkLocaleStats.province},#{linkLocaleStats.city},#{linkLocaleStats.adcode},NOW(), NOW(), 0 ) " +
            "ON DUPLICATE KEY UPDATE cnt = cnt + #{linkLocaleStats.cnt};")
    void shortLinkLocaleState(@Param("linkLocaleStats") LinkLocaleStatsDO linkLocaleStats);

    /**
     * 获取单个短链接的地区访问数据
     * @param requestParam
     * @return
     */
    @Select("select province,sum(cnt) as cnt from t_link_locale_stats" +
            " where full_short_url=#{param.fullShortUrl} and gid=#{param.gid}  " +
            "and date between #{param.startDate} and #{param.endDate} " +
            "group by full_short_url,gid,province;")
    List<LinkLocaleStatsDO> listLocaleByShortLink(@Param("param")ShortLinkStatsReqDTO requestParam);


    /**
     * 获取单个短链接的地区访问数据
     * @param requestParam
     * @return
     */
    @Select("select province,sum(cnt) as cnt from t_link_locale_stats" +
            " where gid=#{param.gid}  " +
            "and date between #{param.startDate} and #{param.endDate} " +
            "group by gid,province;")
    List<LinkLocaleStatsDO> listGroupLocaleByShortLink(@Param("param") ShortLinkGroupStatsReqDTO requestParam);
}
