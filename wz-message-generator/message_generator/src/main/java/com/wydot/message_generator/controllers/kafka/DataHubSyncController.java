package com.wydot.message_generator.controllers.kafka;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.message_generators.cwz.CwzMessageGenerator;
import com.wydot.message_generator.models.sdx.CosmosIdLink;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import wyo.dot.protobuf.CreateRoadEvent;

@RestController
@Slf4j
@RequestMapping("/kafka")
@RequiredArgsConstructor
public class DataHubSyncController {
    private final CwzMessageGenerator cwzMessageGenerator;
    private final CosmosIdLinkRepository cosmosIdLinkRepository;

    public void handleRoadEventUpdate(CreateRoadEvent update) {
        log.info("Received road event update: {}", update.getRoadEvent().getId());
        List<CosmosIdLink> links = cosmosIdLinkRepository.findAllByRoadEventId(update.getRoadEvent().getId());

        if (!links.isEmpty()) {
            handleRoadEventUpdated(update, links);
        } else {
            handleRoadEventCreated(update);
        }
    }

    private void handleRoadEventCreated(CreateRoadEvent created) {
        cwzMessageGenerator.handleRoadEventCreated(created.getRoadEvent(), created.getRoadSubEventsList())
                .doOnSuccess(links -> {
                    log.info("Successfully created road event with ID: {}", created.getRoadEvent().getId());
                })
                .doOnError(error -> {
                    log.error("Failed to create road event with ID: {}. Error: {}",
                            created.getRoadEvent().getId(), error.getMessage());
                })
                .subscribe();
    }

    private void handleRoadEventUpdated(CreateRoadEvent updated, List<CosmosIdLink> links) {
        cwzMessageGenerator.handleRoadEventSyncUpdated(links, updated.getRoadEvent(), updated.getRoadSubEventsList())
                .doOnNext(wasUpdated -> {
                    if (wasUpdated) {
                        log.info("Successfully updated road event with ID: {}", updated.getRoadEvent().getId());
                    } else {
                        log.info("Removed road event with ID {} because no feed was generated",
                                updated.getRoadEvent().getId());
                    }
                })
                .doOnError(error -> {
                    log.error("Failed to update road event with ID: {}. Error: {}",
                            updated.getRoadEvent().getId(), error.getMessage());
                })
                .subscribe();
    }
}
