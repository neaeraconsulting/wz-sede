package wyo.dot.conadmin.road_event;

import com.google.protobuf.InvalidProtocolBufferException;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import wyo.dot.conadmin.road_event.feed.xml.RoadEventsXmlFeedDto;
import wyo.dot.conadmin.road_event.pending.service.PendingRoadEventDecisionDto;
import wyo.dot.conadmin.road_event.service.ConstructionFeedDTO;
import wyo.dot.conadmin.road_event.service.LiveMapEventsDTO;
import wyo.dot.conadmin.road_event.service.PendingRoadEventDto;
import wyo.dot.conadmin.road_event.service.RoadEventGetDto;
import wyo.dot.conadmin.road_event.service.RoadEventPutDto;
import wyo.dot.conadmin.road_event.service.RoadEventService;

@RestController
@RequestMapping(path = "/api/road-events")
@RequiredArgsConstructor
public class RoadEventController {

  private final RoadEventService roadEventService;

  @GetMapping
  @Operation(
      summary = "List all road events",
      description =
          "Returns a list of all road events with support for pagination, sorting, and search. ",
      operationId = "listRoadEvents")
  public Page<RoadEventGetDto> list(
      @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable,
      @RequestParam(required = false, defaultValue = "false")
          boolean includeResultsWithProjectAssignments,
      @RequestParam(required = false) String search,
      @RequestParam(required = false) List<String> statuses,
      @RequestParam(required = false) List<String> workZoneTypes) {
    return roadEventService.getAll(
        pageable, search, includeResultsWithProjectAssignments, statuses, workZoneTypes);
  }

  @GetMapping("/{id}")
  @Operation(
      summary = "Get road event by ID",
      description = "Returns a single road event by its ID",
      operationId = "getRoadEventById")
  public RoadEventGetDto getById(@PathVariable Long id) {
    return roadEventService.getById(id);
  }

  @PostMapping
  @Operation(
      summary = "Add a new road event",
      description = "Creates a new road event in the database.",
      operationId = "addRoadEvent")
  public RoadEventGetDto add(@Valid @RequestBody RoadEventPutDto roadEventPutDto) {
    return roadEventService.add(roadEventPutDto);
  }

  @PutMapping
  @Operation(
      summary = "Update a road event",
      description = "Updates an existing road event in the database.",
      operationId = "updateRoadEvent")
  public RoadEventGetDto update(@Valid @RequestBody RoadEventPutDto roadEventPutDto) {
    return roadEventService.update(roadEventPutDto);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "Delete a road event",
      description = "Deletes an existing road event by its ID.",
      operationId = "deleteRoadEvent")
  public void delete(@PathVariable Long id) {
    roadEventService.delete(id);
  }

  @GetMapping("/pending")
  @Operation(
      summary = "List pending road events",
      description =
          "Returns a paginated list of pending road events that require approval or rejection. These are updates from external sources waiting for review. "
              + "Items in the content array may be null if the road event failed to parse (e.g., invalid or corrupt protobuf data).",
      operationId = "getPendingRoadEvents")
  public Page<@Nullable PendingRoadEventDto> getPendingRoadEvents(
      @PageableDefault(size = 20) Pageable pageable) {
    return roadEventService.getAllPending(pageable);
  }

  @GetMapping("/pending/decisions")
  @Operation(
      summary = "List pending road event decisions",
      description =
          "Returns a paginated, read-only list of pending road event decision records"
              + " (SUBMITTED, ACCEPTED, REJECTED) filtered by action timestamp range (UTC), with"
              + " an inclusive start and exclusive end."
              + " relatedRoadEventId is populated for ACCEPTED decisions with the road event"
              + " created or updated during approval.",
      operationId = "getPendingRoadEventDecisions")
  public Page<PendingRoadEventDecisionDto> getPendingRoadEventDecisions(
      @RequestParam Instant start,
      @RequestParam Instant end,
      @PageableDefault(size = 20) Pageable pageable) {
    return roadEventService.getPendingRoadEventDecisions(start, end, pageable);
  }

  @DeleteMapping("/pending/{pendingRequestId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "Reject a pending road event",
      description =
          "Rejects a pending road event update by its request ID, removing it from the approval queue without applying the changes.",
      operationId = "rejectPendingRoadEvent")
  public void rejectPendingRoadEvent(@PathVariable String pendingRequestId) {
    roadEventService.rejectPendingRoadEvent(Long.valueOf(pendingRequestId));
  }

  @PutMapping("/pending/{pendingRequestId}")
  @Operation(
      summary = "Approve a pending road event",
      description =
          "Approves the pending road event associated with the provided pendingRequestId. The approvedState becomes the"
              + "new state of the relatedRoadEvent. The pendingRequestId is stored in PendingRoadEventDto.source.requestId",
      operationId = "approvePendingRoadEvent")
  public void approvePendingRoadEvent(
      @PathVariable String pendingRequestId, @Valid @RequestBody RoadEventPutDto approvedState)
      throws InvalidProtocolBufferException {
    roadEventService.approvePendingRoadEvent(approvedState, Long.valueOf(pendingRequestId));
  }

  @PutMapping("/{roadEventId}/project/{projectId}")
  @Operation(
      summary = "Assign the road event to an existing project.",
      description = "Assigns the road event with the given ID to the project with the given ID.",
      operationId = "assignToProject")
  public void assignToProject(
      @PathVariable @PositiveOrZero Long roadEventId,
      @PathVariable @PositiveOrZero Long projectId) {
    roadEventService.assignToProject(roadEventId, projectId);
  }

  @DeleteMapping("/{roadEventId}/project")
  @Operation(
      summary = "Removes project assignment from the road event.",
      description =
          "Removes the project assignment from the road event. Does nothing if there is no existing project assignment.",
      operationId = "unassignFromProject")
  public void unassignFromProject(@PathVariable Long roadEventId) {
    roadEventService.unassignFromProject(roadEventId);
  }

  @GetMapping("/feeds/511-live-map")
  @Operation(
      summary = "List road events for 511 / TMC Live Map",
      description =
          "Returns a list of road events filtered and formatted for the 511 / TMC Live Map.",
      operationId = "listRoadEventsFor511LiveMap")
  public LiveMapEventsDTO listFor511LiveMap(
      @RequestParam(required = false) String town, @RequestParam(required = false) String route) {
    return roadEventService.listFor511LiveMap(town, route);
  }

  @GetMapping(path = "/feeds/xml", produces = "application/xml")
  @Operation(
      summary = "List road events in XML format",
      description =
          "Returns a list of road events formatted as XML. This is used to support the Iteris 511 Phone system aggregators maintained outside of the scope of this project.",
      operationId = "listRoadEventsXml")
  public RoadEventsXmlFeedDto listXml() {
    return roadEventService.getXmlFeed();
  }

  @GetMapping("/feeds/construction")
  @Operation(
      summary = "List road events for Construction JSON Feed",
      description =
          "Returns a list of road events filtered and formatted for the aggregation logic of the construction feed.",
      operationId = "listRoadEventsForConstructionFeed")
  public ConstructionFeedDTO getConstructionFeed() {
    return roadEventService.getConstructionFeed();
  }
}
