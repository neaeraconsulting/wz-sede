package com.wydot.message_generator.cleanup_tasks;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.datahub.DataHubApi;
import com.wydot.message_generator.models.sdx.CosmosIdLink;
import com.wydot.message_generator.sdx.SdxApiService;

import reactor.core.publisher.Mono;

class ExpiredMessageCleanupTaskTest {
    private CosmosIdLinkRepository cosmosIdLinkRepository;
    private DataHubApi dataHubApi;
    private SdxApiService sdxApi;
    private ExpiredMessageCleanupTask cleanupTask;

    @BeforeEach
    void setUp() {
        MessageCleanupTaskProperties properties = new MessageCleanupTaskProperties();
        properties.setEnabled(true);
        cosmosIdLinkRepository = mock(CosmosIdLinkRepository.class);
        dataHubApi = mock(DataHubApi.class);
        sdxApi = mock(SdxApiService.class);
        cleanupTask = new ExpiredMessageCleanupTask(properties, cosmosIdLinkRepository, dataHubApi, sdxApi);
    }

    @Test
    void checksEveryDeployedRoadEventAndDeletesOnlyExpiredMessages() {
        CosmosIdLink expiredLink = new CosmosIdLink("expired-message", 101L);
        CosmosIdLink activeLink = new CosmosIdLink("active-message", 202L);
        when(cosmosIdLinkRepository.findAll()).thenReturn(List.of(expiredLink, activeLink));
        when(dataHubApi.getExpiredRoadEvents(List.of(101L, 202L))).thenReturn(Mono.just(new Long[] { 101L }));
        when(sdxApi.deleteWorkZone("expired-message")).thenReturn(Mono.empty());

        cleanupTask.removeExpiredMessages();

        verify(dataHubApi).getExpiredRoadEvents(List.of(101L, 202L));
        verify(sdxApi).deleteWorkZone("expired-message");
        verify(cosmosIdLinkRepository).delete("expired-message");
    }

    @Test
    void skipsDataHubLookupWhenThereAreNoDeployedRoadEvents() {
        when(cosmosIdLinkRepository.findAll()).thenReturn(List.of());

        cleanupTask.removeExpiredMessages();

        verifyNoInteractions(dataHubApi, sdxApi);
    }
}
