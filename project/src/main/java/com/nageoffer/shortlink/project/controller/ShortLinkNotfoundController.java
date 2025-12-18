package com.nageoffer.shortlink.project.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @Date 2025/12/18 13:33
 * @Author 唐晓聪
 */
@Controller
public class ShortLinkNotfoundController {
    /**
     * 短链接不存在跳转页面
     */
    @RequestMapping("/page/notfound")
    public String notfound() {
        return "notfound";
    }
}
