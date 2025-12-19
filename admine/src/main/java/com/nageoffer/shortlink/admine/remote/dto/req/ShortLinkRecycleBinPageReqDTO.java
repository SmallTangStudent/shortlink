package com.nageoffer.shortlink.admine.remote.dto.req;


import cn.hutool.db.Page;
import lombok.Data;

import java.util.List;

/**
 * @Date 2025/12/19 15:33
 * @Author 唐晓聪
 * 回收站短链接分页请求参数
 */
@Data
public class ShortLinkRecycleBinPageReqDTO extends Page {
    private List<String> gidList;
}
