package com.developer.gabiback.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "auditoriaExecutor")
    public Executor auditoriaExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);      // Threads mínimas ativas
        executor.setMaxPoolSize(5);       // Máximo de threads simultâneas gravando log
        executor.setQueueCapacity(500);   // Fila de logs aguardando gravação
        executor.setThreadNamePrefix("LogAuditoria-");
        executor.initialize();
        return executor;
    }
}