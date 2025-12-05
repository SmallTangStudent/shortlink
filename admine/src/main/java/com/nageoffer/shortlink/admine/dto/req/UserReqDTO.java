package com.nageoffer.shortlink.admine.dto.req;


import lombok.Data;

/**
 * @Date 2025/12/4 22:57
 * @Author 唐晓聪
 */
@Data
public class UserReqDTO {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String mail;
}
