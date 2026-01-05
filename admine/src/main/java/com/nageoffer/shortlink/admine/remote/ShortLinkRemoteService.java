package com.nageoffer.shortlink.admine.remote;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nageoffer.shortlink.admine.common.biz.user.UserContext;
import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.dto.req.ShortLinkBatchCreateReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.ShortLinkBatchCreateRespDTO;
import com.nageoffer.shortlink.admine.remote.dto.req.*;
import com.nageoffer.shortlink.admine.remote.dto.resp.*;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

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
        // 获取当前用户信息
        String username = UserContext.getUsername();
        // 获取token（从请求头）
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";
        
        String s = HttpRequest.post("http://127.0.0.1:8001/api/short-link/v1/create")
                .header("username", username)
                .header("token", token)
                .header("Content-Type", "application/json")
                .body(JSON.toJSONString(shortLinkCreateReqDTO))
                .execute()
                .body();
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
        // 获取当前用户信息
        String username = UserContext.getUsername();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("gid", shortLinkPageReqDTO.getGid());
        requestMap.put("current", shortLinkPageReqDTO.getCurrent());
        requestMap.put("orderTag", shortLinkPageReqDTO.getOrderTag());
        requestMap.put("size", shortLinkPageReqDTO.getSize());

        String resultPageStr = HttpRequest.get("http://127.0.0.1:8001/api/short-link/v1/page")
                .header("username", username)
                .header("token", token)
                .form(requestMap)
                .execute()
                .body();
        return JSON.parseObject(resultPageStr, new TypeReference<>() {
        });
    }

    /**
     * 统计分组内的短链接数量
     */
    default Result<List<ShortLinkGroupCountQueryRespDTO>> listGroupShortLinkCount(List<String> requestParam) {
        String username = UserContext.getUsername();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("requestParam", requestParam);

        String resultPageStr = HttpRequest.get("http://127.0.0.1:8001/api/short-link/v1/count")
                .header("username", username)
                .header("token", token)
                .form(requestMap)
                .execute()
                .body();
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
        String username = UserContext.getUsername();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

        String resultStr = HttpRequest.get("http://127.0.0.1:8001/api/short-link/v1/title?url=" + url)
                .header("username", username)
                .header("token", token)
                .execute()
                .body();
        return JSON.parseObject(resultStr, new TypeReference<>() {
        });
    }

    /*
    保持到回收站
     */
    default void save(RecycleBinSaveReqDTO recycleBinSaveReqDTO) {
        String username = UserContext.getUsername();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

        String s = HttpRequest.post("http://127.0.0.1:8001/api/short-link/v1/recycle-bin/save")
                .header("username", username)
                .header("token", token)
                .body(JSON.toJSONString(recycleBinSaveReqDTO))
                .execute()
                .body();
    }


    /**
     * 分页查询回收站短链接
     *
     * @param shortLinkRecycleBinPageReqDTO
     * @return
     */
    default Result<IPage<ShortLinkPageRespDTO>> pageRecvcleBinShortLink(ShortLinkRecycleBinPageReqDTO shortLinkRecycleBinPageReqDTO) {
        String username = UserContext.getUsername();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("gidList", shortLinkRecycleBinPageReqDTO.getGidList());
        requestMap.put("current", shortLinkRecycleBinPageReqDTO.getPageNumber());
        requestMap.put("size", shortLinkRecycleBinPageReqDTO.getPageSize());
        //通过中台获取该用户的全部gid----List<gid>
        String resultPageStr = HttpRequest.get("http://127.0.0.1:8001/api/short-link/v1/recycle-bin/page")
                .header("username", username)
                .header("token", token)
                .form(requestMap)
                .execute()
                .body();
        return JSON.parseObject(resultPageStr, new TypeReference<>() {
        });
    }

    /**
     * 从回收站中进行恢复
     *
     * @param recycleBinRecoverReqDTO
     */
    default void recover(RecycleBinRecoverReqDTO recycleBinRecoverReqDTO) {
        String username = UserContext.getUsername();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

        String s = HttpRequest.post("http://127.0.0.1:8001/api/short-link/v1/recycle-bin/recover")
                .header("username", username)
                .header("token", token)
                .body(JSON.toJSONString(recycleBinRecoverReqDTO))
                .execute()
                .body();
    }

    default void removeRecycleBin(RecycleBinRemoveReqDTO removeReqDTO) {
        String username = UserContext.getUsername();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

        String s = HttpRequest.post("http://127.0.0.1:8001/api/short-link/v1/recycle-bin/remove")
                .header("username", username)
                .header("token", token)
                .body(JSON.toJSONString(removeReqDTO))
                .execute()
                .body();
    }

    default Result<ShortLinkStatsRespDTO> oneShortLinkStats(ShortLinkStatsReqDTO requestParam) {
        String username = UserContext.getUsername();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("fullShortUrl", requestParam.getFullShortUrl());
        requestMap.put("gid", requestParam.getGid());
        requestMap.put("startDate",requestParam.getStartDate());
        requestMap.put("endDate",requestParam.getEndDate());
        //通过中台获取该用户的全部gid----List<gid>
        String resultPageStr = HttpRequest.get("http://127.0.0.1:8001/api/short-link/v1/stats")
                .header("username", username)
                .header("token", token)
                .form(requestMap)
                .execute()
                .body();
        return JSON.parseObject(resultPageStr, new TypeReference<>() {
        });
    }

  default  Result<IPage<ShortLinkStatsAccessRecordRespDTO>> shortLinkStatsAccessRecord(ShortLinkStatsAccessRecordReqDTO requestParam){
      String username = UserContext.getUsername();
      ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
      String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

      Map<String, Object> stringObjectMap = BeanUtil.beanToMap(requestParam, false, true);
      stringObjectMap.remove("orders");
      stringObjectMap.remove("records");

      String resultPageStr = HttpRequest.get("http://127.0.0.1:8001/api/short-link/v1/stats/access-record")
              .header("username", username)
              .header("token", token)
              .form(stringObjectMap)
              .execute()
              .body();
      return JSON.parseObject(resultPageStr, new TypeReference<>() {
      });
  }

   default Result<ShortLinkStatsRespDTO> groupShortLinkStats(ShortLinkGroupStatsReqDTO requestParam){
       String username = UserContext.getUsername();
       ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
       String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

       Map<String, Object> requestMap = new HashMap<>();
       requestMap.put("fullShortUrl", requestParam.getFullShortUrl());
       requestMap.put("gid", requestParam.getGid());
       requestMap.put("startDate",requestParam.getStartDate());
       requestMap.put("endDate",requestParam.getEndDate());
       //通过中台获取该用户的全部gid----List<gid>
       String resultPageStr = HttpRequest.get("http://127.0.0.1:8001/api/short-link/v1/stats/group")
               .header("username", username)
               .header("token", token)
               .form(requestMap)
               .execute()
               .body();
       return JSON.parseObject(resultPageStr, new TypeReference<>() {
       });
   }

   default Result<IPage<ShortLinkStatsAccessRecordRespDTO>> shortLinkGroupStatsAccessRecord(ShortLinkGroupStatsAccessRecordReqDTO requestParam){
       String username = UserContext.getUsername();
       ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
       String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

       Map<String, Object> stringObjectMap = BeanUtil.beanToMap(requestParam, false, true);
       stringObjectMap.remove("orders");
       stringObjectMap.remove("records");

       String resultPageStr = HttpRequest.get("http://127.0.0.1:8001/api/short-link/v1/stats/access-record/group")
               .header("username", username)
               .header("token", token)
               .form(stringObjectMap)
               .execute()
               .body();
       return JSON.parseObject(resultPageStr, new TypeReference<>() {
       });
   }

    /**
     * 批量插入
     * @param requestParam
     * @return
     */
   default Result<ShortLinkBatchCreateRespDTO> batchCreateShortLink(ShortLinkBatchCreateReqDTO requestParam){
       String username = UserContext.getUsername();
       ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
       String token = attributes != null ? attributes.getRequest().getHeader("token") : "";

       String resultBodyStr = HttpRequest.post("http://127.0.0.1:8001/api/short-link/v1/create/batch")
               .header("username", username)
               .header("token", token)
               .header("Content-Type", "application/json")
               .body(JSON.toJSONString(requestParam))
               .execute()
               .body();
       return JSON.parseObject(resultBodyStr, new TypeReference<>() {
       });
   }
}
