package com.xzy.kb.config;

import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 知识库后台索引任务线程池配置。
 */
@Configuration
public class AsyncConfig {

    /**
     * 文档解析和向量化属于耗时任务，单独放到后台线程池执行。
     */
    @Bean("kbTaskExecutor")
    public Executor kbTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("kb-index-");
        executor.initialize();
        return executor;
    }
}
