package com.wydot.message_generator.sdx;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.UUID;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.mongodb.core.MongoTemplate;

import reactor.test.StepVerifier;

class MockSdxApiServiceTest {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(MockSdxApiService.class)
            .withBean(MongoTemplate.class, () -> mock(MongoTemplate.class));

    @Test
    void createsMockWhenSdxIsDisabled() {
        contextRunner.withPropertyValues("sdx.enabled=false").run(context -> {
            assertThat(context).hasSingleBean(SdxApiService.class);
            assertThat(context.getBean(SdxApiService.class)).isInstanceOf(MockSdxApiService.class);
        });
    }

    @Test
    void doesNotCreateMockWhenSdxIsEnabled() {
        contextRunner.withPropertyValues("sdx.enabled=true").run(context ->
                assertThat(context).doesNotHaveBean(SdxApiService.class));
    }

    @Test
    void returnsEmptyResultsForAllRequests() {
        MongoTemplate mongoTemplate = mock(MongoTemplate.class);
        MockSdxApiService sdxApi = new MockSdxApiService(mongoTemplate);

        StepVerifier.create(sdxApi.getWorkZoneFeed()).verifyComplete();
        String firstId = sdxApi.depositWorkZone(null).block();
        String secondId = sdxApi.depositWorkZone(null).block();
        assertThat(UUID.fromString(firstId)).isNotNull();
        assertThat(UUID.fromString(secondId)).isNotNull();
        assertThat(secondId).isNotEqualTo(firstId);
        StepVerifier.create(sdxApi.updateWorkZone("record-1", null)).verifyComplete();
        StepVerifier.create(sdxApi.deleteWorkZone("record-1")).verifyComplete();

        verify(mongoTemplate).insert(any(Document.class), eq("mock_sdx_gets"));
        verify(mongoTemplate, org.mockito.Mockito.times(2)).insert(any(Document.class), eq("mock_sdx_deposits"));
        verify(mongoTemplate).insert(any(Document.class), eq("mock_sdx_updates"));
        verify(mongoTemplate).insert(any(Document.class), eq("mock_sdx_deletes"));
    }

    @Test
    void storesFeedAndRecordIdInOperationCollections() {
        MongoTemplate mongoTemplate = mock(MongoTemplate.class);
        MockSdxApiService sdxApi = new MockSdxApiService(mongoTemplate);

        String cosmosId = sdxApi.depositWorkZone(null).block();
        sdxApi.updateWorkZone("existing-id", null).block();
        sdxApi.deleteWorkZone("deleted-id").block();
        sdxApi.getWorkZoneFeed().blockOptional();

        org.mockito.ArgumentCaptor<Document> deposit = org.mockito.ArgumentCaptor.forClass(Document.class);
        verify(mongoTemplate).insert(deposit.capture(), eq("mock_sdx_deposits"));
        assertThat(deposit.getValue().getString("cosmosId")).isEqualTo(cosmosId);
        assertThat(deposit.getValue().containsKey("feed")).isTrue();
        assertThat(deposit.getValue().get("receivedAt")).isInstanceOf(Instant.class);

        org.mockito.ArgumentCaptor<Document> update = org.mockito.ArgumentCaptor.forClass(Document.class);
        verify(mongoTemplate).insert(update.capture(), eq("mock_sdx_updates"));
        assertThat(update.getValue().getString("cosmosId")).isEqualTo("existing-id");
        assertThat(update.getValue().containsKey("feed")).isTrue();

        org.mockito.ArgumentCaptor<Document> delete = org.mockito.ArgumentCaptor.forClass(Document.class);
        verify(mongoTemplate).insert(delete.capture(), eq("mock_sdx_deletes"));
        assertThat(delete.getValue().getString("cosmosId")).isEqualTo("deleted-id");

        verify(mongoTemplate).insert(any(Document.class), eq("mock_sdx_gets"));
    }
}
