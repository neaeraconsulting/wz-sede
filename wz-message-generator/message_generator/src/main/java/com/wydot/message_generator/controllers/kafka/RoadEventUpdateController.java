package com.wydot.message_generator.controllers.kafka;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.kafka.KafkaTopics;
import com.wydot.message_generator.message_generators.cwz.CwzMessageGenerator;
import com.wydot.message_generator.models.sdx.CosmosIdLink;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.DataHubRoadEventUpdate;
import wyo.dot.protobuf.conadmin.ConAdminRoadEventUpdate;
import wyo.dot.protobuf.conadmin.RoadEventCreated;
import wyo.dot.protobuf.conadmin.RoadEventRemoved;
import wyo.dot.protobuf.conadmin.RoadEventUpdated;

@RestController
@Slf4j
@RequestMapping("/kafka")
@RequiredArgsConstructor
public class RoadEventUpdateController {
    private final CwzMessageGenerator cwzMessageGenerator;
    private final CosmosIdLinkRepository cosmosIdLinkRepository;

    @Autowired
    private KafkaTemplate<String, DataHubRoadEventUpdate> template;

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping("/road_events")
    public Mono<Void> submitRoadEventUpdate(@RequestBody DataHubRoadEventUpdate request) {
        this.template.send(KafkaTopics.CON_ADMIN_ROAD_EVENT_UPDATE, String.valueOf(request.getRequestId()), request);
        return Mono.empty();
    }

    public void handleRoadEventUpdate(ConAdminRoadEventUpdate update) {
        log.info("Received road event update: {}", update.getTypeCase());

        switch (update.getTypeCase()) {
            case CREATED:
                handleRoadEventCreated(update);
                break;
            case UPDATED:
                handleRoadEventUpdated(update);
                break;
            case REMOVED:
                handleRoadEventRemoved(update);
                break;
            default:
                log.warn("Received unrecognized field device update: {}", update.getTypeCase());
        }
    }

    private void handleRoadEventCreated(ConAdminRoadEventUpdate update) {
        RoadEventCreated created = update.getCreated();
        createRoadEvent(created.getRoadEvent(), created.getRoadSubEventsList());
    }

    private void createRoadEvent(RoadEvent roadEvent, List<RoadSubEvent> roadSubEvents) {
        cwzMessageGenerator.handleRoadEventCreated(roadEvent, roadSubEvents)
                .doOnSuccess(links -> {
                    log.info("Successfully created road event with ID: {}", roadEvent.getId());
                })
                .doOnError(error -> {
                    log.error("Failed to create road event with ID: {}. Error: {}",
                            roadEvent.getId(), error.getMessage());
                })
                .subscribe();

    }

    private void handleRoadEventUpdated(ConAdminRoadEventUpdate update) {
        RoadEventUpdated updated = update.getUpdated();
        List<CosmosIdLink> links = cosmosIdLinkRepository.findAllByRoadEventId(updated.getRoadEvent().getId());
        if (!links.isEmpty()) {
            cwzMessageGenerator.handleRoadEventUpdated(links, updated.getRoadEvent(), updated.getRoadSubEventsList())
                    .doOnSuccess(unused -> {
                        log.info("Successfully updated road event with ID: {}", updated.getRoadEvent().getId());
                    })
                    .doOnError(error -> {
                        log.error("Failed to update road event with ID: {}. Error: {}",
                                updated.getRoadEvent().getId(), error.getMessage());
                    })
                    .subscribe();
        } else {
            // Message must not exist - create it
            log.info("Road event with ID {} not found, creating new one", updated.getRoadEvent().getId());
            createRoadEvent(updated.getRoadEvent(), updated.getRoadSubEventsList());
        }
    }

    private void handleRoadEventRemoved(ConAdminRoadEventUpdate update) {
        RoadEventRemoved removed = update.getRemoved();
        List<CosmosIdLink> links = cosmosIdLinkRepository.findAllByRoadEventId(removed.getRoadEventId());
        if (!links.isEmpty()) {
            cwzMessageGenerator.handleRoadEventsDeleted(links)
                    .doOnSuccess(unused -> {
                        log.info("Successfully deleted road event with ID: {}", removed.getRoadEventId());
                    })
                    .doOnError(error -> {
                        log.error("Failed to delete road event with ID: {}. Error: {}",
                                removed.getRoadEventId(), error.getMessage());
                    })
                    .subscribe();
        } else {
            log.warn("Attempted to delete road event with ID {} but no link found", removed.getRoadEventId());
        }
    }
}
