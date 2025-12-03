package com.nageoffer.shortlink.admine.controller;


import com.nageoffer.shortlink.admine.common.convention.result.Result;
import com.nageoffer.shortlink.admine.common.enums.UserErrorCodeEnum;
import com.nageoffer.shortlink.admine.dto.resp.UserRespDTO;
import com.nageoffer.shortlink.admine.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Date 2025/12/3 16:21
 * @Author 唐晓聪
    用户管理控制层
 */
@RestController
@RequiredArgsConstructor//通过构造器进行自动注入
//@RequestMapping("/admine/user")
public class userController {
 private final UserService userService;
    /**
     *提供用户名获取用户信息
     */
    @GetMapping("/api/shortlink/v1/user/{username}")
    public Result<UserRespDTO> user(@PathVariable("username") String username){
        UserRespDTO respDTO = userService.getUserByUsername(username);
        if (respDTO != null) {
            return new Result<UserRespDTO>().setCode("0").setData(respDTO).setMessage("success");
        }
        else {
            return new Result<UserRespDTO>().setCode(UserErrorCodeEnum.USER_NULL.code()).setMessage(UserErrorCodeEnum.USER_NULL.message());
        }
    }

}
