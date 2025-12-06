package com.nageoffer.shortlink.admine.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.nageoffer.shortlink.admine.dao.entity.UserDo;
import com.nageoffer.shortlink.admine.dto.req.UserLoginReqDTO;
import com.nageoffer.shortlink.admine.dto.req.UserReqDTO;
import com.nageoffer.shortlink.admine.dto.req.UserUpdateReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.UserLoginRespDTO;
import com.nageoffer.shortlink.admine.dto.resp.UserRespDTO;

/**
 * @Date 2025/12/3 20:14
 * @Author 唐晓聪
 */
public interface UserService extends IService<UserDo> {
    /**
     * 根据用户名查询用户信息
     * @param userName   用户名
     * @return UserRespDTO   用户返回实体
     */
    UserRespDTO getUserByUsername(String userName);
    Boolean hasUserName(String username);
    void register(UserReqDTO userReqDTO);
    void update(UserUpdateReqDTO userUpdateReqDTO);
    UserLoginRespDTO login(UserLoginReqDTO userLoginReqDTO);
    Boolean checklogin(String name,String token);
    void loginout(String username,String token);
}
