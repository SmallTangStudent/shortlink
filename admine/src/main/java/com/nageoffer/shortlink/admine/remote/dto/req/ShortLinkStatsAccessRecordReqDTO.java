package com.nageoffer.shortlink.admine.remote.dto.req;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nageoffer.shortlink.admine.dao.entity.LinkAccessLogsDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Date 2025/12/31 16:01
 * @Author 唐晓聪
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
/**
 * 短链接监控访问记录请求参数
 */
public class ShortLinkStatsAccessRecordReqDTO extends Page<LinkAccessLogsDO> {
    private String fullShortUrl;
    private String gid;
    private String startDate;
    private String endDate;
}
