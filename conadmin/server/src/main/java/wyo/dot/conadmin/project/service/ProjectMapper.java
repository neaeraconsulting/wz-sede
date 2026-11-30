package wyo.dot.conadmin.project.service;

import java.math.BigDecimal;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Point;
import org.mapstruct.*;
import wyo.dot.conadmin.contractor.ContractorChoiceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceDbo;
import wyo.dot.conadmin.field_device.FieldDeviceDto;
import wyo.dot.conadmin.geo.GeoJSONPoint;
import wyo.dot.conadmin.mappers.ContractorMapper;
import wyo.dot.conadmin.mappers.DateTimeMapper;
import wyo.dot.conadmin.mappers.FieldDeviceDboMapper;
import wyo.dot.conadmin.mappers.HyperlinkMapper;
import wyo.dot.conadmin.project.repo.ProjectDbo;
import wyo.dot.conadmin.project_contacts.repo.ProjectContactDbo;
import wyo.dot.conadmin.project_contacts.service.ProjectContactMapper;
import wyo.dot.conadmin.road_event.service.RoadEventMapper;

@Slf4j
@Mapper(
    componentModel = "spring",
    nullValueIterableMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
    uses = {
      DateTimeMapper.class,
      HyperlinkMapper.class,
      RoadEventMapper.class,
      ProjectContactMapper.class,
      ContractorMapper.class,
      FieldDeviceDboMapper.class
    })
public abstract class ProjectMapper {

  public abstract ProjectDbo partialUpdate(ProjectDbo incoming, @MappingTarget ProjectDbo existing);

  @Mapping(target = "notes", source = "project.tmcNotes")
  @Mapping(target = "id", source = "project.key")
  @Mapping(target = "name", source = "project.name")
  @Mapping(target = "devices", source = "project.roadEvent.fieldDevices")
  @Mapping(target = "contacts", source = "projectContacts")
  @Mapping(target = "status", source = "project.status")
  @Mapping(target = "number", source = "project.projectNumber")
  @Mapping(target = "updatedAt", source = "project.lastUpdated")
  @Mapping(target = "endAt", source = "project.completionDate")
  @Mapping(target = "startAt", source = "project.startDate")
  @Mapping(target = "contractor", source = "contractor")
  @Mapping(target = "districts", expression = "java(stringToDistrictList(project.getDistricts()))")
  public abstract ProjectGetDto toDto(
      ProjectDbo project, ContractorChoiceDbo contractor, List<ProjectContactDbo> projectContacts);

  @Mapping(source = "id", target = "key")
  @Mapping(target = "startDate", source = "startAt")
  @Mapping(target = "completionDate", source = "endAt")
  @Mapping(target = "projectNumber", source = "number")
  @Mapping(target = "tmcNotes", source = "notes")
  // TODO: Once we have districts extracted to new table, update this
  // mapping accordingly
  @Mapping(
      target = "districts",
      expression = "java(districtListToString(request.getDistrictIds()))")
  @Mapping(target = "createdAt", ignore = true) // should be system defined
  @Mapping(target = "contractorFk", ignore = true) // set in the service layer
  @Mapping(target = "contractor", ignore = true) // set in a separate service call
  @Mapping(target = "contacts", ignore = true) // set in a separate service call
  @Mapping(target = "lastUpdated", ignore = true) // should be system defined
  public abstract ProjectDbo putDtoToDbo(ProjectPutDto request);

  protected abstract FieldDeviceDto toDeviceDto(FieldDeviceDbo fieldDeviceDbo);

  protected GeoJSONPoint mapPoint(Point point) {
    if (point == null) {
      return null;
    }
    return new GeoJSONPoint(
        GeoJSONPoint.TypeEnum.POINT,
        List.of(BigDecimal.valueOf(point.getX()), BigDecimal.valueOf(point.getY())));
  }

  public String districtListToString(List<Integer> districts) {
    if (districts == null || districts.isEmpty()) {
      return "-----";
    }
    StringBuilder sb = new StringBuilder();
    for (int i = 1; i < 6; i++) {
      if (districts.contains(i)) {
        sb.append(i);
      } else {
        sb.append("-");
      }
    }
    return sb.toString();
  }

  public List<Integer> stringToDistrictList(String districts) {
    if (districts == null || districts.isEmpty()) {
      return List.of();
    }
    List<Integer> result = new java.util.ArrayList<>();
    for (int i = 0; i < districts.length(); i++) {
      char c = districts.charAt(i);
      if (c >= '1' && c <= '5') {
        result.add(Character.getNumericValue(c));
      }
    }
    return result;
  }

  public String statusToDboString(ProjectStatusDto status) {
    return status.getShortName();
  }

  public ProjectStatusDto stringToStatusDto(String status) {
    return ProjectStatusDto.fromValue(status);
  }

  public abstract ProjectPutDto getDtoToPutDto(ProjectGetDto project);
}
