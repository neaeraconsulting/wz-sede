package com.wydot.message_generator.cleanup_tasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;

import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.datahub.DataHubApi;
import com.wydot.message_generator.sdx.SdxApiService;

class ExpiredMessageCleanupTaskSchedulingTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(SchedulingConfiguration.class)
            .withBean(MessageCleanupTaskProperties.class, () -> new MessageCleanupTaskProperties())
            .withBean(CosmosIdLinkRepository.class, () -> mock(CosmosIdLinkRepository.class))
            .withBean(DataHubApi.class, () -> mock(DataHubApi.class))
            .withBean(SdxApiService.class, () -> mock(SdxApiService.class));

    @Test
    void registersCleanupTaskAndItsScheduledMethod() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(ExpiredMessageCleanupTask.class);
            assertThat(context.getBean(ScheduledAnnotationBeanPostProcessor.class).getScheduledTasks())
                    .hasSize(1);
        });
    }

    @Configuration(proxyBeanMethods = false)
    @EnableScheduling
    @Import(ExpiredMessageCleanupTask.class)
    static class SchedulingConfiguration {
    }
}
