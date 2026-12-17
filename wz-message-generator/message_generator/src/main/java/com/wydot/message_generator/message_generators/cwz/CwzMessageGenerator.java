package com.wydot.message_generator.message_generators.cwz;

import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.geojson.LineString;
import org.geojson.Geometry;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.type.LatLng;
import com.wydot.message_generator.accessors.cwz.CwzRepository;
import com.wydot.message_generator.accessors.cosmos_id_link.CosmosIdLinkRepository;
import com.wydot.message_generator.datahub.DataHubApi;
import com.wydot.message_generator.models.sdx.CosmosIdLink;
import com.wydot.message_generator.models.datahub.LatLngAndMilepost;
import com.wydot.message_generator.models.wz.cwz.CwzFeed;
import com.wydot.message_generator.models.wz.cwz.CwzFeedWrapper;
import com.wydot.message_generator.models.wz.cwz.EventType;
import com.wydot.message_generator.models.wz.cwz.FeedDataSource;
import com.wydot.message_generator.models.wz.cwz.FeedInfo;
import com.wydot.message_generator.models.wz.cwz.LocationMethod;
import com.wydot.message_generator.models.wz.cwz.RelatedRoadEvent;
import com.wydot.message_generator.models.wz.cwz.RelatedRoadEventType;
import com.wydot.message_generator.models.wz.cwz.RoadEventCoreDetails;
import com.wydot.message_generator.models.wz.cwz.RoadEventFeature;
import com.wydot.message_generator.models.wz.cwz.RoadwayDirection;
import com.wydot.message_generator.models.wz.cwz.UnitOfMeasurement;
import com.wydot.message_generator.models.wz.cwz.WorkZoneRoadEvent;
import com.wydot.message_generator.sdx.SdxApiService;
import com.wydot.message_generator.utilities.PathHistoryCompression;
import com.wydot.message_generator.utilities.UpdateProcessorUtils;

import kotlin.Pair;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import wyo.dot.protobuf.RoadEvent;
import wyo.dot.protobuf.RoadSubEvent;
import wyo.dot.protobuf.RoadSubEvent.BaseLayer;
import wyo.dot.protobuf.RoadSubEvent.SpeedReductionLayer;
import wyo.dot.protobuf.RoadSubEvent.WorkerPresenceLayer;

@Slf4j
@Component
public class CwzMessageGenerator {
    private static final double SIGNIFICANT_OVERLAP_METERS = 200.0;
    private static final double METERS_PER_MILE = 1609.344;
    private static final Pattern INTERSTATE_PATTERN = Pattern.compile("(?:RM)?ML(\\d+)[DI]",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern WYDOT_ROUTE_ID_PATTERN = Pattern.compile("(?:RM)?ML\\d+[DI]",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern DIRECTIONAL_ROUTE_ID_PATTERN = Pattern.compile("^(?:RM)?(ML\\d+)([DI])$",
            Pattern.CASE_INSENSITIVE);

    private final SdxApiService sdxApi;
    private final DataHubApi dataHubApi;
    private final CosmosIdLinkRepository cosmosIdLinkRepository;
    private final CwzProperties cwzProperties;
    private final CwzRepository cwzRepository;
    private final ObjectMapper objectMapper;
    private final FeedDataSource dataSource;

    public CwzMessageGenerator(SdxApiService sdxApi, DataHubApi dataHubApi,
            CosmosIdLinkRepository cosmosIdLinkRepository, CwzProperties cwzProperties,
            CwzRepository cwzRepository, ObjectMapper objectMapper) {
        this.sdxApi = sdxApi;
        this.dataHubApi = dataHubApi;
        this.cosmosIdLinkRepository = cosmosIdLinkRepository;
        this.cwzProperties = cwzProperties;
        this.cwzRepository = cwzRepository;
        this.objectMapper = objectMapper;
        this.dataSource = cwzProperties.getDataSource().getFeedDataSource();
    }

    public Mono<List<CosmosIdLink>> handleRoadEventCreated(RoadEvent roadEvent, List<RoadSubEvent> roadSubEvents) {
        return generateCwzMessages(roadEvent, roadSubEvents)
                .flatMap(messages -> {
                    List<CosmosIdLink> existingLinks = cosmosIdLinkRepository
                            .findAllByRoadEventId(roadEvent.getId());
                    if (!existingLinks.isEmpty()) {
                        return updateRoadEventMessages(existingLinks, roadEvent, roadSubEvents, messages);
                    }
                    return Flux.fromIterable(messages)
                            .concatMap(message -> depositWorkZone(roadEvent, roadSubEvents, message, "create"))
                            .collectList();
                });
    }

    public Mono<List<CosmosIdLink>> handleRoadEventUpdated(List<CosmosIdLink> links, RoadEvent roadEvent,
            List<RoadSubEvent> roadSubEvents) {
        return generateCwzMessages(roadEvent, roadSubEvents)
                .flatMap(messages -> updateRoadEventMessages(links, roadEvent, roadSubEvents, messages));
    }

    public Mono<Boolean> handleRoadEventSyncUpdated(List<CosmosIdLink> links, RoadEvent roadEvent,
            List<RoadSubEvent> roadSubEvents) {
        return generateCwzMessages(roadEvent, roadSubEvents)
                .flatMap(messages -> updateRoadEventMessages(links, roadEvent, roadSubEvents, messages)
                        .map(updatedLinks -> !updatedLinks.isEmpty()));
    }

    private Mono<List<CosmosIdLink>> updateRoadEventMessages(List<CosmosIdLink> links, RoadEvent roadEvent,
            List<RoadSubEvent> roadSubEvents, List<GeneratedCwzMessage> messages) {
        List<CosmosIdLink> unmatchedLinks = new ArrayList<>(links);
        return Flux.fromIterable(messages)
                .concatMap(message -> {
                    CosmosIdLink existingLink = unmatchedLinks.stream()
                            .filter(link -> link.isOppositeDirection() == message.oppositeDirection())
                            .findFirst()
                            .orElse(null);
                    if (existingLink == null && !unmatchedLinks.isEmpty()) {
                        existingLink = unmatchedLinks.getFirst();
                    }
                    if (existingLink == null) {
                        return depositWorkZone(roadEvent, roadSubEvents, message, "update");
                    }

                    CosmosIdLink linkToUpdate = existingLink;
                    unmatchedLinks.remove(linkToUpdate);
                    insertCwzWrapper(roadEvent, roadSubEvents, message, "update");
                    CosmosIdLink updatedLink = createCosmosIdLink(linkToUpdate.getCosmosId(), roadEvent, message);
                    return sdxApi.updateWorkZone(linkToUpdate.getCosmosId(), message.feed())
                            .then(Mono.fromRunnable(() -> {
                                if (hasChangedLinkProperties(linkToUpdate, updatedLink)) {
                                    cosmosIdLinkRepository.update(updatedLink);
                                }
                            }))
                            .thenReturn(updatedLink);
                })
                .collectList()
                .flatMap(updatedLinks -> Flux.fromIterable(unmatchedLinks)
                        .concatMap(link -> sdxApi.deleteWorkZone(link.getCosmosId())
                                .doOnSuccess(unused -> cosmosIdLinkRepository.delete(link.getCosmosId())))
                        .then(Mono.just(updatedLinks)));
    }

    public Mono<Void> handleRoadEventDeleted(CosmosIdLink link) {
        return sdxApi.deleteWorkZone(link.getCosmosId())
                .doOnSuccess(unused -> cosmosIdLinkRepository.delete(link.getCosmosId()));
    }

    public Mono<Void> handleRoadEventsDeleted(List<CosmosIdLink> links) {
        return Flux.fromIterable(links)
                .concatMap(link -> sdxApi.deleteWorkZone(link.getCosmosId())
                        .doOnSuccess(unused -> cosmosIdLinkRepository.delete(link.getCosmosId())))
                .then();
    }

    private Mono<CosmosIdLink> depositWorkZone(RoadEvent roadEvent, List<RoadSubEvent> roadSubEvents,
            GeneratedCwzMessage message, String operation) {
        insertCwzWrapper(roadEvent, roadSubEvents, message, operation);
        return sdxApi.depositWorkZone(message.feed())
                .map(cosmosId -> createCosmosIdLink(cosmosId, roadEvent, message))
                .doOnNext(cosmosIdLinkRepository::insert);
    }

    private CosmosIdLink createCosmosIdLink(String cosmosId, RoadEvent roadEvent, GeneratedCwzMessage message) {
        List<String> featureIds = message.feed().getFeatures().stream()
                .map(RoadEventFeature::getId)
                .toList();
        return new CosmosIdLink(cosmosId, roadEvent.getId(), message.oppositeDirection(), featureIds);
    }

    private boolean hasChangedLinkProperties(CosmosIdLink current, CosmosIdLink updated) {
        return !Objects.equals(current.getRoadEventId(), updated.getRoadEventId())
                || current.isOppositeDirection() != updated.isOppositeDirection()
                || !Objects.equals(current.getFeatureIds(), updated.getFeatureIds());
    }

    private void insertCwzWrapper(RoadEvent roadEvent, List<RoadSubEvent> roadSubEvents,
            GeneratedCwzMessage message, String operation) {
        String variant = message.oppositeDirection() ? "opposite" : "primary";
        Instant timestamp = Instant.now();
        cwzRepository.insert(CwzFeedWrapper.builder()
                .id(operation + "_" + variant + "_" + roadEvent.getId() + "_" + timestamp.toEpochMilli())
                .timestamp(timestamp)
                .cwz(message.feed())
                .serializedCwz(serializeCwz(message.feed()))
                .roadEvent(roadEvent)
                .roadSubEvents(roadSubEvents)
                .build());
    }

    private Mono<List<GeneratedCwzMessage>> generateCwzMessages(RoadEvent roadEvent,
            List<RoadSubEvent> roadSubEvents) {
        List<Long> disabledRoadEventIds = cwzProperties.getDisabledRoadEventIds();
        if (disabledRoadEventIds != null && disabledRoadEventIds.contains(roadEvent.getId())) {
            log.info("Skipping CWZ generation for configured road event {}", roadEvent.getId());
            return Mono.just(List.of());
        }

        return generateFromRoadEvent(roadEvent, roadSubEvents)
                .flatMap(primaryFeed -> {
                    GeneratedCwzMessage primary = new GeneratedCwzMessage(primaryFeed, false);
                    List<Long> disabledAlternatingRoadEventIds = cwzProperties.getDisabledAlternatingRoadEventIds();
                    boolean alternatingGenerationDisabled = !cwzProperties.isAlternatingEventGenerationEnabled()
                            || (disabledAlternatingRoadEventIds != null
                                    && disabledAlternatingRoadEventIds.contains(roadEvent.getId()));
                    if (alternatingGenerationDisabled
                            || !hasAlternatingFlow(roadSubEvents)
                            || hasOppositeDirectionOverlap(roadEvent.getId(), roadSubEvents)) {
                        return Mono.just(List.of(primary));
                    }

                    return createOppositeDirectionFeedWithRouteGeometry(primaryFeed, roadSubEvents)
                            .<List<GeneratedCwzMessage>>map(
                                    oppositeFeed -> List.of(primary, new GeneratedCwzMessage(oppositeFeed, true)))
                            .switchIfEmpty(Mono.<List<GeneratedCwzMessage>>fromSupplier(() -> {
                                log.warn("Cannot determine opposite direction for alternating-flow road event {}",
                                        roadEvent.getId());
                                return List.of(primary);
                            }));
                })
                .defaultIfEmpty(List.of());
    }

    private boolean hasAlternatingFlow(List<RoadSubEvent> roadSubEvents) {
        return roadSubEvents.stream()
                .filter(roadSubEvent -> roadSubEvent.getLayerCase() == RoadSubEvent.LayerCase.BASE_LAYER)
                .flatMap(roadSubEvent -> roadSubEvent.getBaseLayer().getLanesList().stream())
                .anyMatch(lane -> lane.getStatus() == wyo.dot.protobuf.LaneStatus.LANE_STATUS_ALTERNATING_FLOW);
    }

    private boolean hasOppositeDirectionOverlap(Long roadEventId, List<RoadSubEvent> roadSubEvents) {
        Set<Long> otherRoadEventIds = cosmosIdLinkRepository.findAll().stream()
                .map(CosmosIdLink::getRoadEventId)
                .filter(Objects::nonNull)
                .filter(id -> !id.equals(roadEventId))
                .collect(java.util.stream.Collectors.toSet());

        for (Long otherRoadEventId : otherRoadEventIds) {
            CwzFeedWrapper existing = cwzRepository.findLatestByRoadEventId(otherRoadEventId);
            if (existing == null || existing.getRoadSubEvents() == null) {
                continue;
            }
            for (RoadSubEvent candidate : roadSubEvents) {
                if (!hasAlternatingFlow(List.of(candidate))) {
                    continue;
                }
                for (RoadSubEvent other : existing.getRoadSubEvents()) {
                    if (hasSignificantOppositeDirectionOverlap(candidate, other)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean hasSignificantOppositeDirectionOverlap(RoadSubEvent roadSubEvent, RoadSubEvent other) {
        double roadStart = Math.min(roadSubEvent.getBeginningMilepost(), roadSubEvent.getEndingMilepost());
        double roadEnd = Math.max(roadSubEvent.getBeginningMilepost(), roadSubEvent.getEndingMilepost());
        double otherStart = Math.min(other.getBeginningMilepost(), other.getEndingMilepost());
        double otherEnd = Math.max(other.getBeginningMilepost(), other.getEndingMilepost());
        double overlapMeters = Math.max(0, Math.min(roadEnd, otherEnd) - Math.max(roadStart, otherStart))
                * METERS_PER_MILE;
        if (overlapMeters < SIGNIFICANT_OVERLAP_METERS) {
            return false;
        }

        for (String routeId : getRouteIds(roadSubEvent)) {
            RouteDirection routeDirection = getRouteDirection(routeId);
            if (routeDirection == null) {
                continue;
            }
            for (String otherRouteId : getRouteIds(other)) {
                RouteDirection otherRouteDirection = getRouteDirection(otherRouteId);
                if (otherRouteDirection != null
                        && routeDirection.route().equals(otherRouteDirection.route())
                        && routeDirection.direction() != otherRouteDirection.direction()) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<String> getRouteIds(RoadSubEvent roadSubEvent) {
        List<String> routeIds = new ArrayList<>(roadSubEvent.getRoadNamesList());
        routeIds.add(roadSubEvent.getRouteId());
        return routeIds.stream()
                .filter(routeId -> WYDOT_ROUTE_ID_PATTERN.matcher(routeId).matches())
                .distinct()
                .toList();
    }

    private RouteDirection getRouteDirection(String routeId) {
        Matcher matcher = DIRECTIONAL_ROUTE_ID_PATTERN.matcher(routeId);
        if (!matcher.matches()) {
            return null;
        }
        return new RouteDirection(matcher.group(1).toUpperCase(), matcher.group(2).toUpperCase().charAt(0));
    }

    CwzFeed createOppositeDirectionFeed(CwzFeed feed) {
        Map<String, String> oppositeFeatureIds = new HashMap<>();
        for (RoadEventFeature feature : feed.getFeatures()) {
            oppositeFeatureIds.put(feature.getId(), getOppositeFeatureId(feature.getId()));
        }
        String firstOppositeFeatureId = feed.getFeatures().isEmpty()
                ? null
                : oppositeFeatureIds.get(feed.getFeatures().getLast().getId());

        List<RoadEventFeature> oppositeFeatures = new ArrayList<>();
        for (RoadEventFeature feature : feed.getFeatures()) {
            WorkZoneRoadEvent properties = feature.getProperties();
            RoadEventCoreDetails coreDetails = properties.getCoreDetails();
            RoadwayDirection oppositeDirection = getOppositeDirection(coreDetails.getDirection());
            if (oppositeDirection == null) {
                return null;
            }

            RoadEventCoreDetails oppositeCoreDetails = coreDetails.toBuilder()
                    .direction(oppositeDirection)
                    .relatedRoadEvents(reverseRelatedRoadEvents(
                            coreDetails.getRelatedRoadEvents(), oppositeFeatureIds, firstOppositeFeatureId))
                    .build();
            WorkZoneRoadEvent oppositeProperties = properties.toBuilder()
                    .coreDetails(oppositeCoreDetails)
                    .beginningReferencePost(properties.getEndingReferencePost())
                    .endingReferencePost(properties.getBeginningReferencePost())
                    .beginningCrossStreet(properties.getEndingCrossStreet())
                    .endingCrossStreet(properties.getBeginningCrossStreet())
                    .isStartDateVerified(properties.getIsEndDateVerified())
                    .isEndDateVerified(properties.getIsStartDateVerified())
                    .isStartPositionVerified(properties.getIsEndPositionVerified())
                    .isEndPositionVerified(properties.getIsStartPositionVerified())
                    .build();
            oppositeFeatures.add(feature.toBuilder()
                    .id(oppositeFeatureIds.get(feature.getId()))
                    .properties(oppositeProperties)
                    .geometry(reverseGeometry(feature.getGeometry()))
                    .build());
        }
        Collections.reverse(oppositeFeatures);
        return feed.toBuilder()
                .features(oppositeFeatures)
                .build();
    }

    private Mono<CwzFeed> createOppositeDirectionFeedWithRouteGeometry(CwzFeed feed,
            List<RoadSubEvent> roadSubEvents) {
        CwzFeed fallbackFeed = createOppositeDirectionFeed(feed);
        if (fallbackFeed == null) {
            return Mono.empty();
        }

        Map<String, RoadEventFeature> oppositeFeaturesById = new HashMap<>();
        for (RoadEventFeature feature : fallbackFeed.getFeatures()) {
            oppositeFeaturesById.put(feature.getId(), feature);
        }

        return Flux.fromIterable(feed.getFeatures())
                .concatMap(feature -> {
                    RoadEventFeature oppositeFeature = oppositeFeaturesById.get(getOppositeFeatureId(feature.getId()));
                    return getOppositeGeometry(feature, oppositeFeature.getProperties(), roadSubEvents)
                            .map(geometry -> oppositeFeature.toBuilder().geometry(geometry).build());
                })
                .collectList()
                .map(oppositeFeatures -> {
                    Collections.reverse(oppositeFeatures);
                    return fallbackFeed.toBuilder()
                            .features(oppositeFeatures)
                            .build();
                });
    }

    private Mono<Geometry<?>> getOppositeGeometry(RoadEventFeature feature,
            WorkZoneRoadEvent oppositeProperties, List<RoadSubEvent> roadSubEvents) {
        String originalRouteId = getRouteIdForFeature(feature, roadSubEvents);
        String oppositeRouteId = originalRouteId == null ? null : getOppositeRouteId(originalRouteId);
        if (oppositeRouteId == null) {
            log.warn("Cannot determine opposite route ID for feature {}; using reversed source geometry",
                    feature.getId());
            return Mono.<Geometry<?>>just(reverseGeometry(feature.getGeometry()));
        }

        Double startMeasure = oppositeProperties.getBeginningReferencePost();
        Double endMeasure = oppositeProperties.getEndingReferencePost();
        if (startMeasure == null || endMeasure == null) {
            log.warn("Missing reference posts for opposite route geometry on feature {}; using reversed source geometry",
                    feature.getId());
            return Mono.<Geometry<?>>just(reverseGeometry(feature.getGeometry()));
        }

        return Mono.defer(() -> dataHubApi.getRouteGeometryWithMeasures(
                        oppositeRouteId, startMeasure, endMeasure))
                .switchIfEmpty(Mono.error(new IllegalStateException("DataHub returned no route geometry points")))
                .<Geometry<?>>map(points -> compressGeometry(toLineString(points)))
                .doOnError(error -> log.warn(
                        "Failed to get opposite route geometry for feature {} on route {}; using reversed source geometry",
                        feature.getId(), oppositeRouteId, error))
                .onErrorResume(error -> Mono.<Geometry<?>>just(reverseGeometry(feature.getGeometry())));
    }

    private String getRouteIdForFeature(RoadEventFeature feature, List<RoadSubEvent> roadSubEvents) {
        if (roadSubEvents.isEmpty() || feature.getProperties().getEndingReferencePost() == null) {
            return null;
        }

        boolean isAscending = roadSubEvents.getFirst().getEndingMilepost()
                > roadSubEvents.getFirst().getBeginningMilepost();
        RoadSubEvent baseRoadSubEvent = null;
        for (RoadSubEvent roadSubEvent : roadSubEvents) {
            if (roadSubEvent.getLayerCase() == RoadSubEvent.LayerCase.BASE_LAYER
                    && isMilepostInEndRange(feature.getProperties().getEndingReferencePost(),
                            roadSubEvent, isAscending)) {
                baseRoadSubEvent = roadSubEvent;
            }
        }
        if (baseRoadSubEvent == null) {
            return null;
        }

        String routeId = baseRoadSubEvent.getRouteId();
        if (routeId != null && DIRECTIONAL_ROUTE_ID_PATTERN.matcher(routeId).matches()) {
            return routeId;
        }
        return baseRoadSubEvent.getRoadNamesList().stream()
                .filter(name -> DIRECTIONAL_ROUTE_ID_PATTERN.matcher(name).matches())
                .findFirst()
                .orElse(null);
    }

    private String getOppositeRouteId(String routeId) {
        Matcher matcher = DIRECTIONAL_ROUTE_ID_PATTERN.matcher(routeId);
        if (!matcher.matches()) {
            return null;
        }
        String prefix = routeId.regionMatches(true, 0, "RM", 0, 2) ? "RM" : "";
        char oppositeDirection = matcher.group(2).equalsIgnoreCase("I") ? 'D' : 'I';
        return prefix + matcher.group(1).toUpperCase(Locale.ROOT) + oppositeDirection;
    }

    private LineString toLineString(List<LatLngAndMilepost> points) {
        if (points == null || points.size() < 2) {
            throw new IllegalStateException("DataHub returned fewer than two route geometry points");
        }

        LineString geometry = new LineString();
        for (LatLngAndMilepost point : points) {
            if (point.getLatLng() == null
                    || !Double.isFinite(point.getLatLng().getLatitude())
                    || !Double.isFinite(point.getLatLng().getLongitude())) {
                throw new IllegalStateException("DataHub returned invalid route geometry coordinates");
            }
            geometry.add(new org.geojson.LngLatAlt(
                    point.getLatLng().getLongitude(), point.getLatLng().getLatitude()));
        }
        return geometry;
    }

    private List<RelatedRoadEvent> reverseRelatedRoadEvents(List<RelatedRoadEvent> relatedRoadEvents,
            Map<String, String> oppositeFeatureIds, String firstOppositeFeatureId) {
        if (relatedRoadEvents == null) {
            return null;
        }

        List<RelatedRoadEvent> reversedRelatedRoadEvents = new ArrayList<>(relatedRoadEvents);
        Collections.reverse(reversedRelatedRoadEvents);
        return reversedRelatedRoadEvents.stream()
                .map(relatedRoadEvent -> {
                    String oppositeId = oppositeFeatureIds.get(relatedRoadEvent.getId());
                    RelatedRoadEventType type = relatedRoadEvent.getType();
                    if (oppositeId != null && (type == RelatedRoadEventType.FIRST_IN_SEQUENCE
                            || type == RelatedRoadEventType.NEXT_IN_SEQUENCE)) {
                        type = oppositeId.equals(firstOppositeFeatureId)
                                ? RelatedRoadEventType.FIRST_IN_SEQUENCE
                                : RelatedRoadEventType.NEXT_IN_SEQUENCE;
                    }
                    return RelatedRoadEvent.builder()
                            .id(oppositeId == null ? relatedRoadEvent.getId() : oppositeId)
                            .type(type)
                            .build();
                })
                .toList();
    }

    private Geometry<?> reverseGeometry(Geometry<?> geometry) {
        if (geometry instanceof LineString lineString) {
            List<org.geojson.LngLatAlt> coordinates = new ArrayList<>(lineString.getCoordinates());
            Collections.reverse(coordinates);
            LineString reversedLineString = new LineString();
            coordinates.forEach(reversedLineString::add);
            return reversedLineString;
        }
        return geometry;
    }

    private RoadwayDirection getOppositeDirection(RoadwayDirection direction) {
        return switch (direction) {
            case NORTHBOUND -> RoadwayDirection.SOUTHBOUND;
            case SOUTHBOUND -> RoadwayDirection.NORTHBOUND;
            case EASTBOUND -> RoadwayDirection.WESTBOUND;
            case WESTBOUND -> RoadwayDirection.EASTBOUND;
            case INNER_LOOP -> RoadwayDirection.OUTER_LOOP;
            case OUTER_LOOP -> RoadwayDirection.INNER_LOOP;
            default -> null;
        };
    }

    private Mono<Void> updateWorkZone(CosmosIdLink link, RoadEvent roadEvent, List<RoadSubEvent> roadSubEvents,
            CwzFeed cwz) {
        cwzRepository.insert(CwzFeedWrapper.builder()
                .id("update_" + roadEvent.getId() + "_" + Instant.now().toEpochMilli())
                .timestamp(Instant.now())
                .cwz(cwz)
                .serializedCwz(serializeCwz(cwz))
                .roadEvent(roadEvent)
                .roadSubEvents(roadSubEvents)
                .build());
        return sdxApi.updateWorkZone(link.getCosmosId(), cwz);
    }

    public Mono<CwzFeed> generateFromRoadEvent(RoadEvent roadEvent, List<RoadSubEvent> roadSubEvents) {
        Instant now = Instant.now();
        if (!roadEvent.hasEndDate()) {
            log.info("Skipping CWZ generation for road event without end date {}", roadEvent.getId());
            return Mono.empty();
        } else if (!Instant.ofEpochSecond(roadEvent.getEndDate().getSeconds(), roadEvent.getEndDate().getNanos())
                .isAfter(now)) {
            log.info("Skipping CWZ generation for expired road event {}", roadEvent.getId());
            return Mono.empty();
        }

        dataSource.setUpdateDate(UpdateProcessorUtils.formatDateTime(Instant.now()));
        List<FeedDataSource> updatedDataSources = List.of(dataSource);

        return generateRoadEventFeatureList(roadEvent, roadSubEvents)
                .map(features -> CwzFeed.builder()
                        .feedInfo(generateFeedInfo(updatedDataSources)
                                .updateDate(UpdateProcessorUtils.formatDateTime(Instant.now())).build())
                        .features(features)
                        .build());
    }

    public Mono<List<RoadEventFeature>> generateRoadEventFeatureList(RoadEvent roadEvent,
            List<RoadSubEvent> roadSubEvents) {
        return Flux.fromIterable(roadSubEvents)
                .flatMap(roadSubEvent -> resolveRoadNames(roadSubEvent)
                        .map(roadNames -> Map.entry(roadSubEvent.getId(), roadNames)))
                .collectMap(Map.Entry::getKey, Map.Entry::getValue)
                .map(resolvedRoadNames -> generateRoadEventFeatureList(roadEvent, roadSubEvents, resolvedRoadNames));
    }

    private List<RoadEventFeature> generateRoadEventFeatureList(RoadEvent roadEvent,
            List<RoadSubEvent> roadSubEvents, Map<Long, List<String>> resolvedRoadNames) {
        List<RoadEventFeature> features = new ArrayList<>();

        // 1. Collect all unique markers
        Set<Double> markerSet = new HashSet<>();
        Map<Double, Pair<String, LatLng>> crossStreetMap = new HashMap<>();
        for (RoadSubEvent rse : roadSubEvents) {
            markerSet.add(rse.getBeginningMilepost());
            markerSet.add(rse.getEndingMilepost());
            crossStreetMap.put(rse.getBeginningMilepost(), new Pair<>(rse.getBeginningCrossStreet(),
                    rse.getLineString().getCoordinates().getCoordinatesList().getFirst()));
            crossStreetMap.put(rse.getEndingMilepost(), new Pair<>(rse.getEndingCrossStreet(),
                    rse.getLineString().getCoordinates().getCoordinatesList().getLast()));
        }

        List<Double> sortedMeasures = markerSet.stream().sorted().toList();
        boolean isAscending = roadSubEvents.get(0).getEndingMilepost() > roadSubEvents.get(0).getBeginningMilepost();
        if (!isAscending) {
            sortedMeasures = sortedMeasures.reversed();
        }

        // Assumption: RoadEvent LineString contains all points within roadSubEvent
        // LineStrings
        Double previousMilepost = null;
        for (Double milepost : sortedMeasures) {
            if (milepost.equals(sortedMeasures.getFirst())) {
                // This is the first element - skip to next iteration
                previousMilepost = milepost;
                continue;
            }

            String previousCrossStreet = crossStreetMap.get(previousMilepost).getFirst();
            LatLng previousLatLng = crossStreetMap.get(previousMilepost).getSecond();

            String currentCrossStreet = crossStreetMap.get(milepost).getFirst();
            LatLng currentLatLng = crossStreetMap.get(milepost).getSecond();

            // End layers which end at this milepost
            BaseLayer baseLayer = null;
            RoadSubEvent baseRoadSubEvent = null;
            SpeedReductionLayer srzLayer = null;
            WorkerPresenceLayer wpLayer = null;
            for (RoadSubEvent rse : roadSubEvents) {
                if (isMilepostInEndRange(milepost, rse, isAscending)) {
                    switch (rse.getLayerCase()) {
                        case BASE_LAYER:
                            baseLayer = rse.getBaseLayer();
                            baseRoadSubEvent = rse;
                            break;
                        case SPEED_REDUCTION_LAYER:
                            srzLayer = rse.getSpeedReductionLayer();
                            break;
                        case WORKER_PRESENCE_LAYER:
                            wpLayer = rse.getWorkerPresenceLayer();
                            break;
                        default:
                            // No-op
                    }
                }
            }
            if (baseLayer == null || baseRoadSubEvent == null) {
                log.warn(
                        "No base layer found for milepost {} in road event {}, skipping feature generation for this milepost range.",
                        milepost, roadEvent.getId());
                previousMilepost = milepost;
                continue;
            }

            WorkZoneRoadEvent.WorkZoneRoadEventBuilder propertiesBuilder = WorkZoneRoadEvent.builder()
                    .coreDetails(generateRoadEventCoreDetails(roadEvent, baseRoadSubEvent,
                            resolvedRoadNames.get(baseRoadSubEvent.getId())))
                    .startDate(UpdateProcessorUtils.formatProtoTimestamp(roadEvent.getStartDate()))
                    .endDate(UpdateProcessorUtils.formatProtoTimestamp(roadEvent.getEndDate()))
                    .isStartDateVerified(false) // TODO: Map from observations
                    .isEndDateVerified(false) // TODO: Map from observations
                    .isStartPositionVerified(false) // TODO: Map from observations
                    .isEndPositionVerified(false) // TODO: Map from observations
                    .workZoneType(UpdateProcessorUtils.getWorkZoneType(roadEvent.getAreaType()))
                    .locationMethod(LocationMethod.CHANNEL_DEVICE_METHOD) // TODO: Map from observations
                    .vehicleImpact(
                            UpdateProcessorUtils.getVehicleImpact(baseLayer.getVehicleImpact()))
                    .lanes(UpdateProcessorUtils.getLanes(baseLayer.getLanesList()))
                    .beginningCrossStreet(previousCrossStreet)
                    .endingCrossStreet(currentCrossStreet)
                    .beginningReferencePost(roundReferencePost(previousMilepost))
                    .endingReferencePost(roundReferencePost(milepost))
                    .referencePostUnit(UnitOfMeasurement.MILES)
                    .typesOfWork(UpdateProcessorUtils.getTypesOfWork(roadEvent.getTypesOfWorkList()))
                    .restrictions(UpdateProcessorUtils.getRestrictions(baseLayer.getRestrictionsList()));

            if (srzLayer != null) {
                propertiesBuilder = propertiesBuilder
                        .reducedSpeedLimitKph(Double.valueOf(srzLayer.getReducedSpeedLimitKph()));
            }

            if (wpLayer != null) {
                propertiesBuilder = propertiesBuilder
                        .workerPresence(UpdateProcessorUtils.getWorkerPresence(wpLayer.getWorkerPresence()));
            } else {
                propertiesBuilder = propertiesBuilder.workerPresence(UpdateProcessorUtils.getWorkerPresence(null));
            }

            String id = getFeatureId(roadEvent.getId(), milepost).toString();
            // TODO: Update ID based on new sub event, and increment when subEvent is closed
            // an none are new
            LineString geometry = getGeometryBetweenPoints(
                    baseRoadSubEvent.getLineString().getCoordinates().getCoordinatesList(),
                    previousLatLng, currentLatLng);
            geometry = compressGeometry(geometry);
            WorkZoneRoadEvent properties = propertiesBuilder.build();
            RoadEventCoreDetails coreDetails = properties.getCoreDetails();
            if (coreDetails.getDirection() == null
                    || coreDetails.getDirection() == RoadwayDirection.UNKNOWN
                    || coreDetails.getDirection() == RoadwayDirection.UNDEFINED) {
                List<LatLng> geometryPoints = geometry.getCoordinates().stream()
                        .map(c -> LatLng.newBuilder().setLatitude(c.getLatitude()).setLongitude(c.getLongitude())
                                .build())
                        .toList();
                coreDetails.setDirection(
                        getRoadwayDirectionFromGeometry(geometryPoints, coreDetails.getRoadNames(),
                                properties.getBeginningReferencePost(), properties.getEndingReferencePost()));
            }
            RoadEventFeature feature = RoadEventFeature.builder()
                    .id(id)
                    .properties(properties)
                    .geometry(geometry)
                    .build();

            // Generate WorkZoneRoadEvent for the current milepost range
            features.add(feature);

            previousMilepost = milepost;
        }

        // Add related road event IDs to each feature
        List<RelatedRoadEvent> relatedRoadEvents = new ArrayList<>();
        for (int i = 0; i < features.size(); i++) {
            RoadEventFeature feature = features.get(i);
            RelatedRoadEventType type = RelatedRoadEventType.NEXT_IN_SEQUENCE;
            if (i == 0) {
                type = RelatedRoadEventType.FIRST_IN_SEQUENCE;
            }
            relatedRoadEvents.add(RelatedRoadEvent.builder().id(feature.getId()).type(type).build());
        }

        for (int i = 0; i < features.size(); i++) {
            RoadEventFeature feature = features.get(i);
            List<RelatedRoadEvent> relatedForFeature = new ArrayList<>(relatedRoadEvents);
            // Remove self from related events
            relatedForFeature.removeIf(rre -> rre.getId().equals(feature.getId()));
            // Set and rely on pass by reference
            feature.getProperties().getCoreDetails().setRelatedRoadEvents(relatedForFeature);
        }

        return features;
    }

    private Double roundReferencePost(Double referencePost) {
        return referencePost == null ? null : Math.round(referencePost * 100.0) / 100.0;
    }

    private LineString compressGeometry(LineString geometry) {
        List<org.geojson.LngLatAlt> compressedCoordinates =
                PathHistoryCompression.generateCompressedPath(geometry.getCoordinates());
        LineString compressedGeometry = new LineString();
        compressedCoordinates.forEach(compressedGeometry::add);
        return compressedGeometry;
    }

    public boolean isMilepostInEndRange(Double milepost, RoadSubEvent rse, boolean isAscending) {
        if (isAscending) {
            return milepost > rse.getBeginningMilepost() && milepost <= rse.getEndingMilepost();
        } else {
            // descending direction, starting milepost larger than ending milepost
            return milepost < rse.getBeginningMilepost() && milepost >= rse.getEndingMilepost();
        }
    }

    public LineString getGeometryBetweenPoints(List<LatLng> allPoints, LatLng startPoint, LatLng endPoint) {
        // Boundary points may come from a different sub event, so match by nearest
        // point
        int startIndex = nearestIndex(allPoints, startPoint);
        int endIndex = nearestIndex(allPoints, endPoint);

        List<LatLng> segmentPoints = new ArrayList<>();
        if (startIndex != -1 && endIndex != -1 && startIndex != endIndex) {
            int from = Math.min(startIndex, endIndex);
            int to = Math.max(startIndex, endIndex);
            segmentPoints.addAll(allPoints.subList(from, to + 1));
            if (startIndex > endIndex) {
                java.util.Collections.reverse(segmentPoints);
            }
        } else {
            log.warn("Could not match segment boundaries to sub event points, using full sub event geometry.");
            segmentPoints.addAll(allPoints);
        }

        return UpdateProcessorUtils.getLineStringFromLatLngs(segmentPoints);
    }

    private int nearestIndex(List<LatLng> points, LatLng target) {
        int best = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < points.size(); i++) {
            double dLat = points.get(i).getLatitude() - target.getLatitude();
            double dLng = points.get(i).getLongitude() - target.getLongitude();
            double dist = dLat * dLat + dLng * dLng;
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        return best;
    }

    public RoadEventCoreDetails generateRoadEventCoreDetails(RoadEvent roadEvent, RoadSubEvent roadSubEvent) {
        List<String> roadNames = new ArrayList<>(roadSubEvent.getRoadNamesList());
        roadNames.add(roadSubEvent.getRouteId());
        return generateRoadEventCoreDetails(roadEvent, roadSubEvent, roadNames);
    }

    private RoadEventCoreDetails generateRoadEventCoreDetails(RoadEvent roadEvent, RoadSubEvent roadSubEvent,
            List<String> roadNames) {
        return RoadEventCoreDetails.builder()
                .dataSourceId(this.dataSource.getDataSourceId()) // TODO: map data sources used in feature
                .eventType(EventType.WORK_ZONE)
                .roadNames(roadNames)
                .direction(UpdateProcessorUtils.getRoadwayDirection(roadSubEvent.getDirection()))
                .name(roadEvent.getName())
                .description(roadEvent.getDescription())
                .creationDate(null) // TODO: Lookup creation date
                .updateDate(UpdateProcessorUtils.formatDateTime(Instant.now())) // TODO: Lookup update date
                .build();
    }

    Mono<List<String>> resolveRoadNames(RoadSubEvent roadSubEvent) {
        List<String> roadNames = new ArrayList<>(roadSubEvent.getRoadNamesList());
        roadNames.add(roadSubEvent.getRouteId());

        List<String> routeIds = roadNames.stream()
                .filter(name -> WYDOT_ROUTE_ID_PATTERN.matcher(name).matches())
                .distinct()
                .toList();

        return Flux.fromIterable(routeIds)
                .flatMap(routeId -> resolveRoadName(routeId, roadSubEvent.getBeginningMilepost(),
                        roadSubEvent.getEndingMilepost())
                        .map(roadName -> Map.entry(routeId, roadName))
                        .onErrorResume(error -> {
                            log.warn("Failed to resolve road name for route {}; continuing without a resolved name",
                                    routeId, error);
                            return Mono.empty();
                        }))
                .collectMap(Map.Entry::getKey, Map.Entry::getValue)
                .map(resolvedNames -> resolveRoadNameList(roadNames, resolvedNames));
    }

    private Mono<String> resolveRoadName(String routeId, double startMeasure, double endMeasure) {
        Mono<String> roadNameLookup = dataHubApi.getRoadName(routeId, startMeasure, endMeasure);
        if (routeId.startsWith("RM")) {
            String routeIdWithoutPrefix = routeId.substring(2);
            return roadNameLookup
                    .onErrorResume(error -> {
                        log.debug("Road-name lookup failed for route {}; retrying without RM", routeId, error);
                        return Mono.empty();
                    })
                    .switchIfEmpty(Mono.defer(() -> {
                        log.debug("No road name returned for route {}; retrying without RM", routeId);
                        return dataHubApi.getRoadName(routeIdWithoutPrefix, startMeasure, endMeasure)
                                .onErrorResume(error -> Mono.empty());
                    }))
                    .switchIfEmpty(Mono.defer(() -> {
                        log.warn("DataHub returned no road name for route {} or {}; continuing without a resolved name",
                                routeId, routeIdWithoutPrefix);
                        return Mono.empty();
                    }));
        }

        return roadNameLookup
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("DataHub returned no road name for route {}; continuing without a resolved name",
                            routeId);
                    return Mono.empty();
                }));
    }

    private List<String> resolveRoadNameList(List<String> roadNames, Map<String, String> resolvedNames) {
        Set<String> normalizedNames = new HashSet<>();
        return roadNames.stream()
                .map(roadName -> resolvedNames.getOrDefault(roadName, roadName))
                .filter(roadName -> roadName == null || normalizedNames.add(roadName.toLowerCase(Locale.ROOT)))
                .toList();
    }

    public RoadwayDirection getRoadwayDirectionFromGeometry(List<LatLng> points, List<String> roadNames) {
        return getRoadwayDirectionFromGeometry(points, roadNames, null, null);
    }

    public RoadwayDirection getRoadwayDirectionFromGeometry(List<LatLng> points, List<String> roadNames,
            Double beginningMilepost, Double endingMilepost) {
        // Compute direction of geometry from start to end
        if (points == null || points.size() < 2) {
            return RoadwayDirection.UNKNOWN;
        }

        if (roadNames != null && beginningMilepost != null && endingMilepost != null
                && !beginningMilepost.equals(endingMilepost)) {
            for (String roadName : roadNames) {
                if (roadName == null) {
                    continue;
                }
                Matcher matcher = INTERSTATE_PATTERN.matcher(roadName.trim());
                if (!matcher.matches()) {
                    continue;
                }
                char lastDigit = matcher.group(1).charAt(matcher.group(1).length() - 1);
                boolean increasingMileposts = endingMilepost > beginningMilepost;
                if (lastDigit == '0') {
                    return increasingMileposts ? RoadwayDirection.EASTBOUND : RoadwayDirection.WESTBOUND;
                } else if (lastDigit == '5') {
                    return increasingMileposts ? RoadwayDirection.NORTHBOUND : RoadwayDirection.SOUTHBOUND;
                }
            }
        }

        LatLng start = points.get(0);
        LatLng end = points.get(points.size() - 1);
        double heading = computeHeadingDegrees(start, end);

        if (heading >= 315 || heading < 45) {
            return RoadwayDirection.NORTHBOUND;
        } else if (heading < 135) {
            return RoadwayDirection.EASTBOUND;
        } else if (heading < 225) {
            return RoadwayDirection.SOUTHBOUND;
        }
        return RoadwayDirection.WESTBOUND;
    }

    // Initial great-circle bearing in degrees [0, 360), clockwise from north
    private double computeHeadingDegrees(LatLng start, LatLng end) {
        double lat1 = Math.toRadians(start.getLatitude());
        double lat2 = Math.toRadians(end.getLatitude());
        double dLng = Math.toRadians(end.getLongitude() - start.getLongitude());
        double y = Math.sin(dLng) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLng);
        return (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
    }

    public FeedInfo.FeedInfoBuilder generateFeedInfo(List<FeedDataSource> dataSources) {
        return FeedInfo.builder()
                .publisher(cwzProperties.getPublisher())
                .version("1.0")
                .license("https://creativecommons.org/publicdomain/zero/1.0/")
                .dataSources(dataSources)
                .updateFrequency(300)
                .contactName(cwzProperties.getContactName())
                .contactEmail(cwzProperties.getContactEmail());
    }

    private String serializeCwz(CwzFeed cwz) {
        try {
            return objectMapper.writeValueAsString(cwz);
        } catch (Exception e) {
            log.error("Error serializing CWZ Feed: {}", e.getMessage());
            return null;
        }
    }

    private UUID getFeatureId(Long roadSubEventId, Double startMilepost) {
        String idString = roadSubEventId + "_" + startMilepost;
        return UUID.nameUUIDFromBytes(idString.getBytes(StandardCharsets.UTF_8));
    }

    private String getOppositeFeatureId(String featureId) {
        return UUID.nameUUIDFromBytes(("opposite_" + featureId).getBytes(StandardCharsets.UTF_8)).toString();
    }

    private record GeneratedCwzMessage(CwzFeed feed, boolean oppositeDirection) {
    }

    private record RouteDirection(String route, char direction) {
    }
}
