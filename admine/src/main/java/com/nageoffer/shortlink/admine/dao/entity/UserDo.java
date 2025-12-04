package com.nageoffer.shortlink.admine.dao.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.nageoffer.shortlink.admine.common.serialize.PhoneDesensitizationSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Date 2025/12/3 18:48
 * @Author 唐晓聪
 * 用户持久层实体
 */
@TableName("t_user")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDo {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String mail;
    private Long deletionTime;
    private Date createTime;
    private Date updateTime;
    private Integer delFlag;
}
