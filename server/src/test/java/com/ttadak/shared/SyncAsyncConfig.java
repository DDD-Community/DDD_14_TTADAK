package com.ttadak.shared;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.SyncTaskExecutor;

/**
 * {@code @Async} 메서드를 부른 스레드에서 실행한다. 테스트가 sleep 없이 뽑기의 결과를 확인한다. {@code AsyncConfig}가 만든 Executor 빈을 부른 스레드에서 실행하는
 * Executor로 바꾼다.
 */
@TestConfiguration(proxyBeanMethods = false)
public class SyncAsyncConfig {

    @Bean
    static BeanPostProcessor syncTaskExecutorPostProcessor() {
        return new BeanPostProcessor() {

            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) {
                if (TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME.equals(beanName)) {
                    return new SyncTaskExecutor();
                }

                return bean;
            }

        };
    }

}
