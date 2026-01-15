package com.nageoffer.shortlink.project.mq.consumer;


import com.alibaba.fastjson2.JSON;
import com.nageoffer.shortlink.project.common.constant.RocketMQConstant;
import com.nageoffer.shortlink.project.dto.biz.ShortLinkStatsRecordDTO;
import com.nageoffer.shortlink.project.mq.domain.MessageWrapper;
import com.nageoffer.shortlink.project.service.ShortLinkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * @Date 2026/1/15 17:51
 * @Author
 */

/**
 * @Author 唐晓聪
 * @Description: 延迟访问统计消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = RocketMQConstant.STATS_TOPIC_KEY,
        selectorExpression = RocketMQConstant.STATS_TAG_KEY,
        consumerGroup = RocketMQConstant.STATS_CG_KEY
)
public class ShortLinkStatsMQConsumer implements RocketMQListener<MessageWrapper<ShortLinkStatsRecordDTO>> {

    private final ShortLinkService shortLinkService;

    @Override
    public void onMessage(MessageWrapper<ShortLinkStatsRecordDTO> message) {
        log.info("[访问统计Consumer] 开始消费：{}", JSON.toJSONString(message));
        ShortLinkStatsRecordDTO shortLinkStatsRecordDTO = message.getMessage();
        try {
            // 消费就是存入数据库
            shortLinkService.shortLinkStats(null, null, shortLinkStatsRecordDTO);
        } catch (Throwable ex) {
            log.error("[访问统计Consumer] 短链接：{} 访问统计服务失败", shortLinkStatsRecordDTO.getFullShortUrl(), ex);
            throw ex;
        }
    }
}