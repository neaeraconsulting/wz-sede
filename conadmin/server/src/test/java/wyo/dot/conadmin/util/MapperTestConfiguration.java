package wyo.dot.conadmin.util;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import wyo.dot.conadmin.contact.service.ContactMapperImpl;
import wyo.dot.conadmin.contact_type.ContactTypeMapperImpl;
import wyo.dot.conadmin.delay.DelayMapperImpl;
import wyo.dot.conadmin.event_recurrence.service.EventRecurrenceMapperImpl;
import wyo.dot.conadmin.mappers.BBoxMapperImpl;
import wyo.dot.conadmin.mappers.ContractorMapperImpl;
import wyo.dot.conadmin.mappers.DateTimeMapperImpl;
import wyo.dot.conadmin.mappers.FieldDeviceDboMapperImpl;
import wyo.dot.conadmin.mappers.GeometryMapperImpl;
import wyo.dot.conadmin.mappers.HyperlinkMapperImpl;
import wyo.dot.conadmin.mappers.LatLngMapperImpl;
import wyo.dot.conadmin.mappers.ProjectProtoMapperImpl;
import wyo.dot.conadmin.mappers.TimestampMapperImpl;
import wyo.dot.conadmin.project.service.ProjectMapperImpl;
import wyo.dot.conadmin.project_contacts.service.ProjectContactMapperImpl;
import wyo.dot.conadmin.road_event.pending.service.PendingRoadEventMapperImpl;
import wyo.dot.conadmin.road_event.service.LiveMapEventsMapperImpl;
import wyo.dot.conadmin.road_event.service.RoadEventMapperImpl;
import wyo.dot.conadmin.road_event.service.RoadEventProtoMapperImpl;
import wyo.dot.conadmin.road_event.service.WorkTypeMapperImpl;
import wyo.dot.conadmin.road_event.service.update_source.DataHubUpdateSourceMapperImpl;
import wyo.dot.conadmin.road_sub_event.layer.service.LayerMapperImpl;
import wyo.dot.conadmin.road_sub_event.service.RoadSubEventMapperImpl;
import wyo.dot.conadmin.town.service.TownMapperImpl;

/**
 * Test configuration that provides all MapStruct mapper implementations needed for integration
 * tests. This configuration registers all mapper beans and their dependencies.
 */
@TestConfiguration
public class MapperTestConfiguration {

  @Bean
  public DateTimeMapperImpl dateTimeMapper() {
    return new DateTimeMapperImpl();
  }

  @Bean
  public LayerMapperImpl layerMapper() {
    return new LayerMapperImpl();
  }

  @Bean
  public HyperlinkMapperImpl hyperlinkMapper() {
    return new HyperlinkMapperImpl();
  }

  @Bean
  public TimestampMapperImpl timestampMapper() {
    return new TimestampMapperImpl();
  }

  @Bean
  public GeometryMapperImpl geometryMapper() {
    return new GeometryMapperImpl();
  }

  @Bean
  public BBoxMapperImpl bboxMapper() {
    return new BBoxMapperImpl();
  }

  @Bean
  public LatLngMapperImpl latLngMapper() {
    return new LatLngMapperImpl();
  }

  @Bean
  public FieldDeviceDboMapperImpl fieldDeviceDboMapper() {
    return new FieldDeviceDboMapperImpl();
  }

  @Bean
  public ContractorMapperImpl contractorMapper() {
    return new ContractorMapperImpl();
  }

  @Bean
  public EventRecurrenceMapperImpl eventRecurrenceMapper() {
    return new EventRecurrenceMapperImpl();
  }

  @Bean
  public ContactTypeMapperImpl contactTypeMapper() {
    return new ContactTypeMapperImpl();
  }

  @Bean
  public ContactMapperImpl contactMapper() {
    return new ContactMapperImpl();
  }

  @Bean
  public RoadEventProtoMapperImpl roadEventProtoMapper() {
    return new RoadEventProtoMapperImpl();
  }

  @Bean
  public DataHubUpdateSourceMapperImpl dataHubUpdateSourceMapper() {
    return new DataHubUpdateSourceMapperImpl();
  }

  @Bean
  public RoadSubEventMapperImpl roadSubEventMapper() {
    return new RoadSubEventMapperImpl();
  }

  @Bean
  public RoadEventMapperImpl roadEventMapper() {
    return new RoadEventMapperImpl();
  }

  @Bean
  public ProjectProtoMapperImpl projectProtoMapper() {
    return new ProjectProtoMapperImpl();
  }

  @Bean
  public TownMapperImpl townMapper() {
    return new TownMapperImpl();
  }

  @Bean
  public LiveMapEventsMapperImpl liveMapEventsMapper() {
    return new LiveMapEventsMapperImpl();
  }

  @Bean
  public PendingRoadEventMapperImpl pendingRoadEventMapper() {
    return new PendingRoadEventMapperImpl();
  }

  @Bean
  public ProjectContactMapperImpl projectContactMapper() {
    return new ProjectContactMapperImpl();
  }

  @Bean
  public ProjectMapperImpl projectMapper() {
    return new ProjectMapperImpl();
  }

  @Bean
  public DelayMapperImpl delayMapper() {
    return new DelayMapperImpl();
  }

  @Bean
  public WorkTypeMapperImpl workTypeMapper() {
    return new WorkTypeMapperImpl();
  }
}
