package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nageoffer.shortlink.project.dao.entity.LinkAccessLogsDO;
import com.nageoffer.shortlink.project.dao.entity.LinkAccessStatsDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkGroupStatsReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsReqDTO;
import com.nageoffer.shortlink.project.dto.resp.ShortLinkStatsTopIpRespDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Date 2025/12/30 19:17
 * @Author 唐晓聪
 * 访问日志监控持久层
 */
@Mapper
public interface LinkAccessLogsMapper extends BaseMapper<LinkAccessLogsDO> {
    /**
     * 访问单个短链接指定时间段内ip访问次数---高频访问
     * @param requestParam
     * @return
     */
    @Select("select ip,count(*) as cnt from t_link_access_logs" +
            " where full_short_url=#{param.fullShortUrl} and gid=#{param.gid} and " +
            "create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY" +
            " group by full_short_url,gid,ip")
    List<ShortLinkStatsTopIpRespDTO> listTopIpByShortLink(@Param("param") ShortLinkStatsReqDTO requestParam);

    /**
     * 访问分组指定时间段内ip访问次数---高频访问
     * @param requestParam
     * @return
     */
    @Select("select ip,count(*) as cnt from t_link_access_logs" +
            " where gid=#{param.gid} and " +
            "create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY" +
            " group by gid,ip")
    List<ShortLinkStatsTopIpRespDTO> listTopGroupIpByShortLink(@Param("param") ShortLinkGroupStatsReqDTO requestParam);



    /**
     *
     * @param requestParam
     * @return    查询某个短链接在指定时间内部访问的新老访客的数量各是多少
     */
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
    HashMap<String, Object> findUvTypeCntByShortLink(@Param("param") ShortLinkStatsReqDTO requestParam);


    /**
     *
     * @param requestParam
     * @return    查询某个短链接在指定时间内部访问的新老访客的数量各是多少
     */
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
            "   gid = #{param.gid} " +
            "    GROUP BY " +
            "        user " +
            ") AS user_counts;")
    HashMap<String, Object> findUvTypeCntByGroup(@Param("param") ShortLinkGroupStatsReqDTO requestParam);


    /**
     * 访问单个短链接指定时间内访问记录监控数据----判断每个访客的类型-----新老访客
     * @param
     * @return
     */
    @Select("<script> " +
            "SELECT " +
            "    user, " +
            "    CASE " +
            "        WHEN MIN(create_time) BETWEEN #{startDate} AND #{endDate} THEN '新访客' " +
            "        ELSE '老访客' " +
            "    END AS uvType " +
            "FROM " +
            "    t_link_access_logs " +
            "WHERE " +
            "    full_short_url = #{fullShortUrl} " +
            "    AND gid = #{gid} " +
            "    AND user IN " +
            "    <foreach item='item' index='index' collection='userAccessLogsList' open='(' separator=',' close=')'> " +
            "        #{item} " +
            "    </foreach> " +
            "GROUP BY " +
            "    user;" +
            "    </script>"
    )
    //三个以上的参数应该封装为实体进行传参
    List<Map<String, Object>> selectUvTypeByUsers(@Param("gid") String gid,
                                                  @Param("fullShortUrl") String fullShortUrl,
                                                  @Param("startDate") String startDate,
                                                  @Param("endDate") String endDate,
                                                  @Param("userAccessLogsList") List<String> userAccessLogsList);

    /**
     * 查询指定短链接在指定期限内的的pv uv uip
     * @param requestParam
     * @return
     */
    @Select("select count(user) as pv , " +
            " count(distinct user) as uv , " +
            "count(distinct ip) as uip " +
            "from t_link_access_logs where " +
            " full_short_url = #{param.fullShortUrl} and " +
            " gid = #{param.gid} and " +
            " create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY " +
            " group by full_short_url,gid ;")
    LinkAccessStatsDO findPvUvUipStatsByShortLink(@Param("param") ShortLinkStatsReqDTO requestParam);

    /**
     * 查询指定分组在指定期限内的的pv uv uip
     * @param requestParam
     * @return
     */
    @Select("select count(user) as pv , " +
            " count(distinct user) as uv , " +
            " count(distinct ip) as uip " +
            "from t_link_access_logs where " +
            " gid = #{param.gid} and " +
            " create_time >= #{param.startDate} and create_time < #{param.endDate} + INTERVAL 1 DAY " +
            " group by gid ;")
    LinkAccessStatsDO findGroupPvUvUipStatsByShortLink(@Param("param") ShortLinkGroupStatsReqDTO requestParam);
    /**
     * 访问分组指定时间内访问记录监控数据----判断每个访客的类型-----新老访客
     * @param
     * @return
     */
    @Select("<script> " +
            "SELECT " +
            "    user, " +
            "    CASE " +
            "        WHEN MIN(create_time) BETWEEN #{startDate} AND #{endDate} THEN '新访客' " +
            "        ELSE '老访客' " +
            "    END AS uvType " +
            "FROM " +
            "    t_link_access_logs " +
            "WHERE " +
            "    gid = #{gid} " +
            "    AND user IN " +
            "    <foreach item='item' index='index' collection='userAccessLogsList' open='(' separator=',' close=')'> " +
            "        #{item} " +
            "    </foreach> " +
            "GROUP BY " +
            "    user;" +
            "    </script>"
    )
    //三个以上的参数应该封装为实体进行传参
    List<Map<String, Object>> selectGroupUvTypeByUsers(@Param("gid") String gid,
                                                       @Param("startDate") String startDate,
                                                       @Param("endDate") String endDate,
                                                       @Param("userAccessLogsList") List<String> userAccessLogsList);

}
