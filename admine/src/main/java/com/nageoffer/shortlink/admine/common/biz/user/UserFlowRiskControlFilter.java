package com.nageoffer.shortlink.admine.common.biz.user;


import com.alibaba.fastjson2.JSON;
import com.google.common.collect.Lists;
import com.nageoffer.shortlink.admine.common.convention.exception.ClientException;
import com.nageoffer.shortlink.admine.common.convention.result.Results;
import com.nageoffer.shortlink.admine.config.UserFlowRiskControlConfiguration;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Optional;

import static com.nageoffer.shortlink.admine.common.convention.errorcode.BaseErrorCode.FLOW_LIMIT_ERROR;

/**
 * @Date 2026/1/8 15:56
 * @Author 唐晓聪
 */
@RequiredArgsConstructor
@Slf4j
public class UserFlowRiskControlFilter implements Filter {

    private static final String USER_FLOW_RISK_CONTROL_LUA_SCRIPT_PATH = "lua/user_flow_risk_control.lua";
    private final UserFlowRiskControlConfiguration userFlowRiskControlConfiguration;
    private final StringRedisTemplate stringRedisTemplate;
    /**
     * 实现用户流量风控过滤器
     * @param request
     * @param response
     * @param filterChain
     * @throws IOException
     * @throws ServletException
     * 每次访问需要调用redis中的increment进行递增   这个操作是原子性的，但是还需要设置过期时间--两步操作和一起就不是原子的了
     * 所以使用lua脚本实现
     */
    @SneakyThrows
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        //创建一个可以执行lua脚本的执行对象.而且脚本返回值为Long类型
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
        //设置脚本路径----new ResourceScriptSource---创建lua脚本路径----创建资源路径---引入路径
        redisScript.setScriptSource(new ResourceScriptSource(new ClassPathResource(USER_FLOW_RISK_CONTROL_LUA_SCRIPT_PATH)));
       //设置返回值类型
        redisScript.setResultType(Long.class);
        //设置用户名---防止非空值的判断---就是即使没有登录也要有值进行后期判断
        String username = Optional.ofNullable(UserContext.getUsername()).orElse("other");
        Long result = null;
        try {
            result = stringRedisTemplate.execute(redisScript, Lists.newArrayList(username),
                    userFlowRiskControlConfiguration.getTimeWindow());
        }
        catch (Throwable ex) {
            log.error("执行用户请求流量限制LUA脚本出错", ex);
            returnJson((HttpServletResponse) response, JSON.toJSONString(Results.failure(new ClientException(FLOW_LIMIT_ERROR))));
        }if (result == null || result > userFlowRiskControlConfiguration.getMaxAccessCount()) {
            returnJson((HttpServletResponse) response, JSON.toJSONString(Results.failure(new ClientException(FLOW_LIMIT_ERROR))));
        }
        filterChain.doFilter(request, response);
    }
    private void returnJson(HttpServletResponse response, String json) throws Exception {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=utf-8");
        try (PrintWriter writer = response.getWriter()) {
            writer.print(json);
        }
    }
}
