package wyo.dot.conadmin.road_event.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.BaseLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.SpeedReductionLayerDbo;
import wyo.dot.conadmin.road_sub_event.layer.repo.WorkerPresenceLayerDbo;
import wyo.dot.conadmin.road_sub_event.repo.RoadSubEventDbo;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapper;

class LiveMapEventsMapperTest {

  @Test
  void toFeatureFromGroup_usesLatestUpdateAcrossAllLayers() {
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(1L);
    var base = subEvent(roadEvent);
    base.setBaseLayer(new BaseLayerDbo());
    var workers = subEvent(roadEvent);
    workers.setWorkerPresenceLayer(new WorkerPresenceLayerDbo());

    var older = Instant.parse("2026-01-01T12:00:00Z");
    var newer = Instant.parse("2026-01-02T12:00:00Z");
    var roadSubEventMapper = mock(RoadSubEventMapper.class);
    when(roadSubEventMapper.getLastUpdated(base)).thenReturn(older);
    when(roadSubEventMapper.getLastUpdated(workers)).thenReturn(newer);

    var mapper = spy(new LiveMapEventsMapperImpl());
    ((LiveMapEventsMapper) mapper).roadSubEventMapper = roadSubEventMapper;
    doReturn(new LiveMapEventsDTO.LiveMapPropertiesDTO()).when(mapper).toProperties(base);

    var feature = mapper.toFeatureFromGroup(List.of(base, workers));

    assertThat(feature.getProperties().getLastUpdated()).isEqualTo(newer);
  }

  @Test
  void toFeatureFromGroup_usesLowestSpeedRegardlessOfInputOrder() {
    var roadEvent = new RoadEventDbo();
    roadEvent.setId(1L);
    var base = subEvent(roadEvent);
    base.setBaseLayer(new BaseLayerDbo());
    var speed45 = speedSubEvent(roadEvent, 45);
    var speed25 = speedSubEvent(roadEvent, 25);
    var mapper = mapperWithStubbedProperties(base);

    var higherSpeedFirst = mapper.toFeatureFromGroup(List.of(base, speed45, speed25));
    var lowerSpeedFirst = mapper.toFeatureFromGroup(List.of(base, speed25, speed45));

    assertThat(higherSpeedFirst.getProperties().getReducedSpeedLimitMph()).isEqualTo(25);
    assertThat(lowerSpeedFirst.getProperties().getReducedSpeedLimitMph()).isEqualTo(25);
  }

  private static LiveMapEventsMapperImpl mapperWithStubbedProperties(RoadSubEventDbo base) {
    var mapper = spy(new LiveMapEventsMapperImpl());
    ((LiveMapEventsMapper) mapper).roadSubEventMapper = mock(RoadSubEventMapper.class);
    doReturn(new LiveMapEventsDTO.LiveMapPropertiesDTO()).when(mapper).toProperties(base);
    return mapper;
  }

  private static RoadSubEventDbo speedSubEvent(RoadEventDbo roadEvent, int speed) {
    var subEvent = subEvent(roadEvent);
    var speedLayer = new SpeedReductionLayerDbo();
    speedLayer.setReducedSpeedLimitMph(speed);
    subEvent.setSpeedReductionLayer(speedLayer);
    return subEvent;
  }

  private static RoadSubEventDbo subEvent(RoadEventDbo roadEvent) {
    var subEvent = new RoadSubEventDbo();
    subEvent.setRoadEvent(roadEvent);
    subEvent.setRoute("I80");
    subEvent.setFromRm(BigDecimal.TEN);
    subEvent.setToRm(BigDecimal.valueOf(12));
    return subEvent;
  }
}
