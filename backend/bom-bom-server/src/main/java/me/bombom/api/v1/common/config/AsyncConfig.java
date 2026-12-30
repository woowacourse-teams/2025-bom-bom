package me.bombom.api.v1.common.config;

import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Slf4j
@EnableAsync
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor(AsyncExecutorProperties props) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(props.getCorePoolSize());
        executor.setMaxPoolSize(props.getMaxPoolSize());
        executor.setQueueCapacity(props.getQueueCapacity());
        executor.setThreadNamePrefix("async-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }

    @Bean(name = "markAsReadExecutor")
    public Executor markAsReadExecutor(MarkAsReadAsyncExecutorProperties props) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(props.getCorePoolSize());
        executor.setMaxPoolSize(props.getMaxPoolSize());
        executor.setQueueCapacity(props.getQueueCapacity());
        executor.setThreadNamePrefix("mark-as-read-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }

    @Bean(name = "inquiryDiscordExecutor")
    public Executor inquiryDiscordExecutor(InquiryDiscordAsyncExecutorProperties props) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(props.getCorePoolSize());
        executor.setMaxPoolSize(props.getMaxPoolSize());
        executor.setQueueCapacity(props.getQueueCapacity());
        executor.setThreadNamePrefix("inquiry-discord-");
        executor.setRejectedExecutionHandler((runnable, threadPoolExecutor) ->
                log.error("[문의 Discord 알림 거부] 알림 작업이 거부되어 유실되었습니다. task={}, "
                                + "isShutdown={}, activeCount={}, poolSize={}/{}, queueSize={}/{}",
                        runnable,
                        threadPoolExecutor.isShutdown(),
                        threadPoolExecutor.getActiveCount(),
                        threadPoolExecutor.getPoolSize(), props.getMaxPoolSize(),
                        threadPoolExecutor.getQueue().size(), props.getQueueCapacity()));
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "bomiUnlockExecutor")
    public Executor bomiUnlockExecutor(BomiUnlockAsyncExecutorProperties props) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(props.getCorePoolSize());
        executor.setMaxPoolSize(props.getMaxPoolSize());
        executor.setQueueCapacity(props.getQueueCapacity());
        executor.setThreadNamePrefix("bomi-unlock-");
        executor.setRejectedExecutionHandler((runnable, threadPoolExecutor) ->
                log.error("[봄이 해금 거부] 해금 작업이 거부되어 유실되었습니다. task={}, "
                                + "isShutdown={}, activeCount={}, poolSize={}/{}, queueSize={}/{}",
                        runnable,
                        threadPoolExecutor.isShutdown(),
                        threadPoolExecutor.getActiveCount(),
                        threadPoolExecutor.getPoolSize(), props.getMaxPoolSize(),
                        threadPoolExecutor.getQueue().size(), props.getQueueCapacity()));
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) -> log.error(
                "[Async 예외] {}.{}() | params: {}",
                method.getDeclaringClass().getSimpleName(),
                method.getName(),
                Arrays.toString(params),
                ex
        );
    }
}
