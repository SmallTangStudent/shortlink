package com.nageoffer.shortlink.admine.remote;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.remote.dto.req.*;
import com.nageoffer.shortlink.admine.remote.dto.resp.*;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Date 2025/12/13 23:12
 * @Author 唐晓聪
 * 短链接中台远程调用服务----只需要简单的远程调用，不需要具体的逻辑
 */
public interface ShortLinkRemoteService {
    /**
     * 新增短链接
     *
     * @param shortLinkCreateReqDTO
     * @return
     */
    default Result<ShortLinkCreateRespDTO> addShortLink(ShortLinkCreateReqDTO shortLinkCreateReqDTO) {

        String s = HttpUtil.post("http://127.0.0.1:8001/api/short-link/v1/create", JSON.toJSONString(shortLinkCreateReqDTO));
        //进行反序列化
        return JSON.parseObject(s, new TypeReference<Result<ShortLinkCreateRespDTO>>() {
        });
    }

    /**
     * 分页查询短链接
     *
     * @param shortLinkPageReqDTO
     * @return
     */
    default Result<IPage<ShortLinkPageRespDTO>> pageShortLink(ShortLinkPageReqDTO shortLinkPageReqDTO) {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("gid", shortLinkPageReqDTO.getGid());
        requestMap.put("current", shortLinkPageReqDTO.getCurrent());
        requestMap.put("orderTag", shortLinkPageReqDTO.getOrderTag());
        requestMap.put("size", shortLinkPageReqDTO.getSize());
        String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/page", requestMap);
        return JSON.parseObject(resultPageStr, new TypeReference<>() {
        });
    }

    /**
     * 统计分组内的短链接数量
     */
    default Result<List<ShortLinkGroupCountQueryRespDTO>> listGroupShortLinkCount(List<String> requestParam) {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("requestParam", requestParam);
        String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/count", requestMap);
        return JSON.parseObject(resultPageStr, new TypeReference<>() {
        });
    }

    /**
     * 获取目标网站标题功能
     *
     * @param url
     * @return
     */
    default Result<String> getTitleByUrl(@RequestParam("url") String url) {
        String resultStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/title?url=" + url);
        return JSON.parseObject(resultStr, new TypeReference<>() {
        });
    }

    /*
    保持到回收站
     */
    default void save(RecycleBinSaveReqDTO recycleBinSaveReqDTO) {
        String s = HttpUtil.post("http://127.0.0.1:8001/api/short-link/v1/recycle-bin/save", JSON.toJSONString(recycleBinSaveReqDTO));
    }


    /**
     * 分页查询回收站短链接
     *
     * @param shortLinkRecycleBinPageReqDTO
     * @return
     */
    default Result<IPage<ShortLinkPageRespDTO>> pageRecvcleBinShortLink(ShortLinkRecycleBinPageReqDTO shortLinkRecycleBinPageReqDTO) {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("gidList", shortLinkRecycleBinPageReqDTO.getGidList());
        requestMap.put("current", shortLinkRecycleBinPageReqDTO.getPageNumber());
        requestMap.put("size", shortLinkRecycleBinPageReqDTO.getPageSize());
        //通过中台获取该用户的全部gid----List<gid>
        String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/recycle-bin/page", requestMap);
        return JSON.parseObject(resultPageStr, new TypeReference<>() {
        });
    }

    /**
     * 从回收站中进行恢复
     *
     * @param recycleBinRecoverReqDTO
     */
    default void recover(RecycleBinRecoverReqDTO recycleBinRecoverReqDTO) {
        String s = HttpUtil.post("http://127.0.0.1:8001/api/short-link/v1/recycle-bin/recover", JSON.toJSONString(recycleBinRecoverReqDTO));
    }

    default void removeRecycleBin(RecycleBinRemoveReqDTO removeReqDTO) {
        String s = HttpUtil.post("http://127.0.0.1:8001/api/short-link/v1/recycle-bin/remove", JSON.toJSONString(removeReqDTO));

    }

    default Result<ShortLinkStatsRespDTO> oneShortLinkStats(ShortLinkStatsReqDTO requestParam) {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("fullShortUrl", requestParam.getFullShortUrl());
        requestMap.put("gid", requestParam.getGid());
        requestMap.put("startDate",requestParam.getStartDate());
        requestMap.put("endDate",requestParam.getEndDate());
        //通过中台获取该用户的全部gid----List<gid>
        String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/stats", requestMap);
        return JSON.parseObject(resultPageStr, new TypeReference<>() {
        });
    }

  default  Result<IPage<ShortLinkStatsAccessRecordRespDTO>> shortLinkStatsAccessRecord(ShortLinkStatsAccessRecordReqDTO requestParam){
      Map<String, Object> stringObjectMap = BeanUtil.beanToMap(requestParam, false, true);
      stringObjectMap.remove("orders");
      stringObjectMap.remove("records");

      String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/stats/access-record",stringObjectMap);
      return JSON.parseObject(resultPageStr, new TypeReference<>() {
      });
  }

   default Result<ShortLinkStatsRespDTO> groupShortLinkStats(ShortLinkGroupStatsReqDTO requestParam){
       Map<String, Object> requestMap = new HashMap<>();
       requestMap.put("fullShortUrl", requestParam.getFullShortUrl());
       requestMap.put("gid", requestParam.getGid());
       requestMap.put("startDate",requestParam.getStartDate());
       requestMap.put("endDate",requestParam.getEndDate());
       //通过中台获取该用户的全部gid----List<gid>
       String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/stats/group", requestMap);
       return JSON.parseObject(resultPageStr, new TypeReference<>() {
       });
   }

   default Result<IPage<ShortLinkStatsAccessRecordRespDTO>> shortLinkGroupStatsAccessRecord(ShortLinkGroupStatsAccessRecordReqDTO requestParam){
       Map<String, Object> stringObjectMap = BeanUtil.beanToMap(requestParam, false, true);
       stringObjectMap.remove("orders");
       stringObjectMap.remove("records");
       String resultPageStr = HttpUtil.get("http://127.0.0.1:8001/api/short-link/v1/stats/access-record/group",stringObjectMap);
       return JSON.parseObject(resultPageStr, new TypeReference<>() {
       });
   }
}
