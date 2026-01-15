package com.nageoffer.shortlink.project.config;


import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @Date 2026/1/8 23:02
 * @Author 唐晓聪
 */
@Component
public class SentinelRuleConfig implements InitializingBean {
    @Override
    public void afterPropertiesSet() throws Exception {
        List<FlowRule> rules = new ArrayList<>();//创建限流规则列表
        FlowRule createOrderRule = new FlowRule();//创建单个限流规则对象
        createOrderRule.setResource("create_short-link");//针对的是创建短链接的接口的限流操作
        createOrderRule.setGrade(RuleConstant.FLOW_GRADE_QPS);//选择QPS作为限流维度
        createOrderRule.setCount(1);                        //定义每秒最多允许的请求数----QPS
        rules.add(createOrderRule);      //加入到List集合中
        FlowRuleManager.loadRules(rules);//加载生效
    }
}
