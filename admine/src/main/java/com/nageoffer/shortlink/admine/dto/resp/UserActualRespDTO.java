package com.nageoffer.shortlink.admine.dto.resp;


import lombok.Data;

/**
 * @Date 2025/12/4 19:42
 * @Author 唐晓聪
 */
@Data
public class UserActualRespDTO {
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String mail;
}
