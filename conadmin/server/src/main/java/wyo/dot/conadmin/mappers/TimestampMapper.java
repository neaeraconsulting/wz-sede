package wyo.dot.conadmin.mappers;

import com.google.protobuf.Timestamp;
import com.google.protobuf.util.Timestamps;
import com.google.type.Date;
import com.google.type.TimeOfDay;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.mapstruct.Mapper;

@Mapper
public abstract class TimestampMapper {

  public Timestamp stringToProtoTimestamp(String timestamp) {
    if (timestamp == null) {
      return null;
    }

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
    long epochSeconds =
        LocalDate.parse(timestamp, formatter).atStartOfDay(ZoneOffset.UTC).toEpochSecond();
    return Timestamp.newBuilder().setSeconds(epochSeconds).build();
  }

  public Timestamp instantToProtoTimestamp(Instant instant) {
    if (instant == null) {
      return null;
    }

    return Timestamps.fromMillis(instant.toEpochMilli());
  }

  public Instant protoTimeStampToInstant(Timestamp timestamp) {
    if (timestamp == null) {
      return null;
    }

    return Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos());
  }

  public LocalDate protoDateToLocalDate(Date protoDate) {
    return LocalDate.of(protoDate.getYear(), protoDate.getMonth(), protoDate.getDay());
  }

  public LocalTime protoTimeToLocalTime(TimeOfDay protoTime) {
    return LocalTime.of(protoTime.getHours(), protoTime.getMinutes(), protoTime.getSeconds());
  }

  public LocalDate protoTimestampToLocalDate(Timestamp timestamp) {
    Instant instant = protoTimeStampToInstant(timestamp);
    return instant.atZone(ZoneOffset.UTC).toLocalDate();
  }

  public TimeOfDay localTimeToProto(LocalTime localTime) {
    return TimeOfDay.newBuilder()
        .setHours(localTime.getHour())
        .setMinutes(localTime.getMinute())
        .setNanos(localTime.getNano())
        .build();
  }

  public Date localDateToProto(LocalDate localDate) {
    return Date.newBuilder()
        .setYear(localDate.getYear())
        .setMonth(localDate.getMonthValue())
        .setDay(localDate.getDayOfMonth())
        .build();
  }
}
