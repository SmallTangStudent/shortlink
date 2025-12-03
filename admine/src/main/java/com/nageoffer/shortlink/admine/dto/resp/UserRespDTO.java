package com.nageoffer.shortlink.admine.dto.resp;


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
    private String phone;
    private String mail;
}
