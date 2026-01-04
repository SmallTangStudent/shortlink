package com.nageoffer.shortlink.project.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nageoffer.shortlink.project.dao.entity.ShortLinkDO;
import com.nageoffer.shortlink.project.dto.req.ShortLinkPageReqDTO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * @Date 2025/12/10 20:32
 * @Author 唐晓聪
 */

/**
 * 短链接持久层
 */
public interface ShortLinkMapper extends BaseMapper<ShortLinkDO> {

    /**
     * 短链接访问统计自增
     */
    @Update("update t_link set total_pv=total_pv+#{totalPv},total_uv=total_uv+#{totalUv},total_uip=total_uip+#{totalUip}" +
            " where gid=#{gid} and full_short_url=#{fullShortUrl}")
    void increamStats(
                     @Param("gid") String gid,
                      @Param("fullShortUrl") String fullShortUrl,
                      @Param("totalPv") int totalPv,
                      @Param("totalUv") int totalUv,
                      @Param("totalUip") int totalUip
                        );


    /**
     * 分页统计短链接
     */
    IPage<ShortLinkDO> pageLink(ShortLinkPageReqDTO requestParam);
}
