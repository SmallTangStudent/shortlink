package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nageoffer.shortlink.project.dao.entity.LinkAccessLogsDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsReqDTO;
import com.nageoffer.shortlink.project.dto.resp.ShortLinkStatsTopIpRespDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.HashMap;
import java.util.List;

/**
 * @Date 2025/12/30 19:17
 * @Author 唐晓聪
 * 访问日志监控持久层
 */
@Mapper
public interface LinkAccessLogsMapper extends BaseMapper<LinkAccessLogsDO> {
    @Select("select ip,count(*) as cnt from t_link_access_logs" +
            " where full_short_url=#{param.fullShortUrl} and gid=#{param.gid} and " +
            "create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY" +
            " group by full_short_url,gid,ip")
    List<ShortLinkStatsTopIpRespDTO> listTopIpByShortLink(@Param("param") ShortLinkStatsReqDTO requestParam);

    @Select("SELECT " +
            "  SUM(old_user) AS oldUserCnt, " +
            "  SUM(new_user) AS newUserCnt  " +
            "FROM ( " +
            "    SELECT " +
            "        CASE WHEN COUNT(DISTINCT DATE(create_time)) > 1 THEN 1 ELSE 0 END AS old_user, " +
            "        CASE WHEN COUNT(DISTINCT DATE(create_time)) = 1 AND MAX(create_time) >= #{param.startDate} AND MAX(create_time) <= #{param.endDate} THEN 1 ELSE 0 END AS new_user " +
            "    FROM " +
            "        t_link_access_logs " +
            "    WHERE " +
            "        full_short_url = #{param.fullShortUrl} " +
            "        AND gid = #{param.gid} " +
            "    GROUP BY " +
            "        user " +
            ") AS user_counts;")
    HashMap<String, Object> findUvTypeCntByShortLink(@Param("param")ShortLinkStatsReqDTO requestParam);
}
