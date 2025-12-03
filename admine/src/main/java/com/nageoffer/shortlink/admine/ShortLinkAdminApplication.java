package com.nageoffer.shortlink.admine;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @Date 2025/12/2 23:35
 * @Author 唐晓聪
 */
@SpringBootApplication
@MapperScan("com.nageoffer.shortlink.admine.dao.mapper")
public class ShortLinkAdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShortLinkAdminApplication.class,args);
    }
}
