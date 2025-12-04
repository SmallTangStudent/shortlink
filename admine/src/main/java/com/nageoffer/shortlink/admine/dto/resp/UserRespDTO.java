package com.nageoffer.shortlink.admine.dto.resp;


import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.nageoffer.shortlink.admine.common.serialize.PhoneDesensitizationSerializer;
import lombok.Data;

/**
 * @Date 2025/12/3 20:24
 * @Author 唐晓聪
 * 用户返回参数响应
 */
@Data
public class UserRespDTO {
    private Long id;
    private String username;
    private String realName;
    //返回时进行反序列化脱敏
    @JsonSerialize(using = PhoneDesensitizationSerializer.class)
    private String phone;
    private String mail;
}
