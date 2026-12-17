package com.wydot.message_generator.controllers.kafka;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.message_generators.cwz.CwzMessageGenerator;
import com.wydot.message_generator.models.sdx.CosmosIdLink;

import reactor.core.publisher.Mono;
import wyo.dot.protobuf.CreateRoadEvent;
import wyo.dot.protobuf.RoadEvent;

class DataHubSyncControllerTest {
    private CosmosIdLinkRepository cosmosIdLinkRepository;
    private CwzMessageGenerator cwzMessageGenerator;
    private DataHubSyncController controller;

    @BeforeEach
    void setUp() {
        cosmosIdLinkRepository = mock(CosmosIdLinkRepository.class);
        cwzMessageGenerator = mock(CwzMessageGenerator.class);
        controller = new DataHubSyncController(cwzMessageGenerator, cosmosIdLinkRepository);
    }

    @Test
    void reliesOnGeneratorToDeleteExistingMessageWhenSyncGeneratesNoReplacement() {
        RoadEvent roadEvent = RoadEvent.newBuilder().setId(123L).build();
        CreateRoadEvent update = CreateRoadEvent.newBuilder().setRoadEvent(roadEvent).build();
        List<CosmosIdLink> links = List.of(
                new CosmosIdLink("cosmos-id", roadEvent.getId()),
                new CosmosIdLink("opposite-cosmos-id", roadEvent.getId(), true));
        when(cosmosIdLinkRepository.findAllByRoadEventId(roadEvent.getId())).thenReturn(links);
        when(cwzMessageGenerator.handleRoadEventSyncUpdated(links, roadEvent, List.of()))
                .thenReturn(Mono.just(false));

        controller.handleRoadEventUpdate(update);

        verify(cosmosIdLinkRepository, never()).delete(ArgumentMatchers.anyString());
        verify(cwzMessageGenerator).handleRoadEventSyncUpdated(links, roadEvent, List.of());
    }

    @Test
    void retainsExistingMessageWhenSyncUpdatesIt() {
        RoadEvent roadEvent = RoadEvent.newBuilder().setId(456L).build();
        CreateRoadEvent update = CreateRoadEvent.newBuilder().setRoadEvent(roadEvent).build();
        CosmosIdLink link = new CosmosIdLink("cosmos-id", roadEvent.getId());
        when(cosmosIdLinkRepository.findAllByRoadEventId(roadEvent.getId())).thenReturn(List.of(link));
        when(cwzMessageGenerator.handleRoadEventSyncUpdated(List.of(link), roadEvent, List.of()))
                .thenReturn(Mono.just(true));

        controller.handleRoadEventUpdate(update);

        verify(cwzMessageGenerator).handleRoadEventSyncUpdated(List.of(link), roadEvent, List.of());
        verify(cosmosIdLinkRepository, never()).delete(ArgumentMatchers.anyString());
    }

    @Test
    void doesNotPersistNullLinkWhenCreationGeneratesNoMessage() {
        RoadEvent roadEvent = RoadEvent.newBuilder().setId(789L).build();
        CreateRoadEvent update = CreateRoadEvent.newBuilder().setRoadEvent(roadEvent).build();
        when(cwzMessageGenerator.handleRoadEventCreated(roadEvent, List.of())).thenReturn(Mono.empty());

        controller.handleRoadEventUpdate(update);

        verify(cosmosIdLinkRepository, never()).insert(any(CosmosIdLink.class));
    }
}
