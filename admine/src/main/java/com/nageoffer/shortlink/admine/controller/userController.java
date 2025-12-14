package com.nageoffer.shortlink.admine.controller;


import cn.hutool.core.bean.BeanUtil;
import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.common.convention.result.Results;
import com.nageoffer.shortlink.admine.dto.req.UserLoginReqDTO;
import com.nageoffer.shortlink.admine.dto.req.UserReqDTO;
import com.nageoffer.shortlink.admine.dto.req.UserUpdateReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.UserActualRespDTO;
import com.nageoffer.shortlink.admine.dto.resp.UserLoginRespDTO;
import com.nageoffer.shortlink.admine.dto.resp.UserRespDTO;
import com.nageoffer.shortlink.admine.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @Date 2025/12/3 16:21
 * @Author 唐晓聪
 * 用户管理控制层
 */
@RestController
@RequiredArgsConstructor//通过构造器进行自动注入
//@RequestMapping("/admine/user")
public class userController {
    private final UserService userService;

    /**
     * 提供用户名获取用户信息
     */
    @GetMapping("/api/short-link/admine/v1/user/{username}")
    public Result<UserRespDTO> getUserByUsername(@PathVariable("username") String username) {
        UserRespDTO respDTO = userService.getUserByUsername(username);
            return Results.success(respDTO);
    }
    /**
     * 提供用户名获取用户无脱敏信息
     */
    @GetMapping("/api/short-link/admine/v1/actual/user/{username}")
    public Result<UserActualRespDTO> getUserActualByUsername(@PathVariable("username") String username) {
        UserRespDTO respDTO = userService.getUserByUsername(username);
        return Results.success(BeanUtil.toBean(respDTO,UserActualRespDTO.class) );
    }
    /**
     * 判断用户名是否存在
     */
    @GetMapping("/api/short-link/admine/v1/user/has-username")
    public Result<Boolean> hasUserName(@RequestParam("username") String username){
        Boolean hasUserName = userService.hasUserName(username);
        return Results.success(hasUserName);
    }
    /**
     * 添加用户
     */
    @PostMapping("/api/short-link/admine/v1/user/register")
    public Result<Void> register(@RequestBody UserReqDTO userReqDTO) {
        userService.register(userReqDTO);
        return Results.success();
    }
    /**
     * 更新用户信息
     */
    @PutMapping("/api/short-link/admine/v1/user")
    public Result<Void>update(@RequestBody UserUpdateReqDTO userUpdateReqDTO) {
        userService.update(userUpdateReqDTO);
        return Results.success();
    }
    /**
     * 用户登录
     */
    @PostMapping("/api/short-link/admine/v1/user/login")
    public Result<UserLoginRespDTO> login(@RequestBody UserLoginReqDTO userLoginReqDTO) {
        UserLoginRespDTO loginRespDTO = userService.login(userLoginReqDTO);
        return Results.success(loginRespDTO);
    }
    @GetMapping("/api/short-link/admine/v1/user/check-login")
    public Result<Boolean> checklogin(@RequestHeader("token") String token,@RequestHeader("username")String name) {
        Boolean checkLogin = userService.checklogin(name,token);
        return Results.success(checkLogin);
    }
    @DeleteMapping("/api/short-link/admine/v1/user/logout")
    public Result<Void>loginout(@RequestHeader("username") String username, @RequestHeader("token") String token) {
        userService.loginout(username,token);
        return Results.success();
    }
}
