package wyo.dot.conadmin.road_event.service;

import com.google.protobuf.InvalidProtocolBufferException;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import wyo.dot.conadmin.road_event.feed.xml.RoadEventsXmlFeedDto;
import wyo.dot.conadmin.road_event.pending.service.PendingRoadEventDecisionDto;
import wyo.dot.protobuf.DataHubRoadEventUpdate;

public interface RoadEventService {

  void addPendingRoadEvent(DataHubRoadEventUpdate roadEventUpdate);

  void rejectPendingRoadEvent(Long pendingRequestId);

  void approvePendingRoadEvent(RoadEventPutDto roadEventPutDto, Long pendingRequestId)
      throws InvalidProtocolBufferException;

  Page<@Nullable PendingRoadEventDto> getAllPending(Pageable pageable);

  Page<PendingRoadEventDecisionDto> getPendingRoadEventDecisions(
      Instant start, Instant end, Pageable pageable);

  Page<RoadEventGetDto> getAll(
      Pageable pageable,
      String search,
      boolean includeResultsWithProjectAssignments,
      List<String> statuses,
      List<String> workZoneTypes);

  RoadEventGetDto getById(Long id);

  RoadEventGetDto add(RoadEventPutDto roadEventPutDto);

  RoadEventGetDto update(RoadEventPutDto roadEventPutDto);

  void delete(Long id);

  void assignToProject(@PositiveOrZero Long roadEventId, @PositiveOrZero Long projectId);

  void unassignFromProject(Long roadEventId);

  LiveMapEventsDTO listFor511LiveMap(String town, String route);

  RoadEventsXmlFeedDto getXmlFeed();

  ConstructionFeedDTO getConstructionFeed();
}
