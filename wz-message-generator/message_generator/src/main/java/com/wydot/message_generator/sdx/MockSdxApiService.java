package com.wydot.message_generator.sdx;

import java.time.Instant;
import java.util.UUID;

import org.bson.Document;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import com.wydot.message_generator.models.wz.cwz.CwzFeed;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@ConditionalOnProperty(name = "sdx.enabled", havingValue = "false", matchIfMissing = true)
public class MockSdxApiService implements SdxApiService {
    private static final String DEPOSITS_COLLECTION = "mock_sdx_deposits";
    private static final String UPDATES_COLLECTION = "mock_sdx_updates";
    private static final String DELETES_COLLECTION = "mock_sdx_deletes";
    private static final String GETS_COLLECTION = "mock_sdx_gets";

    private final MongoTemplate mongoTemplate;

    public MockSdxApiService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Mono<CwzFeed> getWorkZoneFeed() {
        return Mono.defer(() -> {
            log.info("Mock SDX request: get work zone feed");
            mongoTemplate.insert(new Document("receivedAt", Instant.now()), GETS_COLLECTION);
            return Mono.empty();
        });
    }

    @Override
    public Mono<String> depositWorkZone(CwzFeed workZoneFeed) {
        return Mono.defer(() -> {
            String cosmosId = UUID.randomUUID().toString();
            log.info("Mock SDX request: deposit work zone: {}", workZoneFeed);
            mongoTemplate.insert(new Document("cosmosId", cosmosId)
                    .append("feed", workZoneFeed)
                    .append("receivedAt", Instant.now()), DEPOSITS_COLLECTION);
            return Mono.just(cosmosId);
        });
    }

    @Override
    public Mono<Void> updateWorkZone(String recordId, CwzFeed workZoneFeed) {
        return Mono.fromRunnable(() -> {
            log.info("Mock SDX request: update work zone recordId={}, feed={}", recordId, workZoneFeed);
            mongoTemplate.insert(new Document("cosmosId", recordId)
                    .append("feed", workZoneFeed)
                    .append("receivedAt", Instant.now()), UPDATES_COLLECTION);
        }).then();
    }

    @Override
    public Mono<Void> deleteWorkZone(String recordId) {
        return Mono.fromRunnable(() -> {
            log.info("Mock SDX request: delete work zone recordId={}", recordId);
            mongoTemplate.insert(new Document("cosmosId", recordId)
                    .append("receivedAt", Instant.now()), DELETES_COLLECTION);
        }).then();
    }
}
