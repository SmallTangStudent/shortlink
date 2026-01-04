package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nageoffer.shortlink.project.dao.entity.LinkDeviceStatsDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkGroupStatsReqDTO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkStatsReqDTO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Date 2025/12/30 21:54
 * @Author 唐晓聪
 */
@Mapper
public interface LinkDeviceStatsMapper extends BaseMapper<LinkDeviceStatsDO> {
    @Insert("INSERT INTO t_link_device_stats (full_short_url, gid, date, cnt, device, create_time, update_time, del_flag) " +
            "VALUES( #{linkDeviceStats.fullShortUrl}, #{linkDeviceStats.gid}, #{linkDeviceStats.date}, #{linkDeviceStats.cnt}, #{linkDeviceStats.device}, NOW(), NOW(), 0) " +
            "ON DUPLICATE KEY UPDATE cnt = cnt +  #{linkDeviceStats.cnt};")
    void shortLinkDeviceState(@Param("linkDeviceStats") LinkDeviceStatsDO linkBrowserStats);

    @Select("select sum(cnt) as cnt,device from t_link_device_stats " +
            "where full_short_url=#{param.fullShortUrl} and gid=#{param.gid} and " +
            "date between #{param.startDate} and #{param.endDate} " +
            "group by device,full_short_url,gid;")
    List<LinkDeviceStatsDO> listDeviceStatsByShortLink(@Param("param")ShortLinkStatsReqDTO requestParam);


    @Select("select sum(cnt) as cnt,device from t_link_device_stats " +
            "where gid=#{param.gid} and " +
            "date between #{param.startDate} and #{param.endDate} " +
            "group by device,gid;")
    List<LinkDeviceStatsDO> listDeviceStatsByGroup(@Param("param") ShortLinkGroupStatsReqDTO requestParam);
}
