package com.ssmth.dpis.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
public class ThreadConfig {
	
	 private static final Logger logger = LoggerFactory.getLogger(ThreadConfig.class);

    @Bean(name = "taskExecutor")
    TaskExecutor taskExecutor() {
    	logger.info("========ThreadConfig class Started {}");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Core thread pool size
        executor.setCorePoolSize(4);

        // Maximum number of threads
        executor.setMaxPoolSize(8);

        // Queue capacity (tasks waiting when all threads are busy)
        executor.setQueueCapacity(50);

        // Thread name prefix (helpful in logs)
        executor.setThreadNamePrefix("dpis-");

        // Rejection policy (what happens when pool is full)
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // Initialize executor
        executor.initialize();

        return executor;
    }
    
    
}
