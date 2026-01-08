package com.nageoffer.shortlink.admine.config;


import com.nageoffer.shortlink.admine.common.biz.user.UserFlowRiskControlFilter;
import com.nageoffer.shortlink.admine.common.biz.user.UserTransmitFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * @Date 2025/12/7 15:17
 * @Author 唐晓聪
 */
@Configuration
public class UserConfiguration {
    /**
     * 用户信息传递过滤器
     */
    @Bean
    public FilterRegistrationBean<UserTransmitFilter> globalUserTransmitFilter(StringRedisTemplate stringRedisTemplate) {
        FilterRegistrationBean<UserTransmitFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new UserTransmitFilter(stringRedisTemplate));
        // 只拦截admin模块的请求路径，不拦截project模块的请求
        registration.addUrlPatterns("/api/short-link/admine/*");
        registration.addUrlPatterns("/api/short-link/admin/*");  // 添加批量创建的路径
        registration.setOrder(0); // 设置优先级
        return registration;
    }
//在配置类中定义注入
    /**
     * 用户操作流量风控过滤器
     */
    @Bean
    @ConditionalOnProperty(name = "short-link.flow-limit.enable", havingValue = "true")
    public FilterRegistrationBean<UserFlowRiskControlFilter> globalUserFlowRiskControlFilter(
            StringRedisTemplate stringRedisTemplate,
            UserFlowRiskControlConfiguration userFlowRiskControlConfiguration)
    {
        FilterRegistrationBean<UserFlowRiskControlFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new UserFlowRiskControlFilter(userFlowRiskControlConfiguration, stringRedisTemplate));
        registration.addUrlPatterns("/*");
        registration.setOrder(10);
        return registration;
    }


}