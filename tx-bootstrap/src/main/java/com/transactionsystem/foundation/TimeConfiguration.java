package com.transactionsystem.foundation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * 提供 UTC {@link Clock} Bean，供账本时间戳等注入。
 */
@Configuration(proxyBeanMethods = false)
public class TimeConfiguration {

    /** 系统 UTC 时钟。 */
    @Bean
    public Clock systemUtcClock() {
        return Clock.systemUTC();
    }
}
