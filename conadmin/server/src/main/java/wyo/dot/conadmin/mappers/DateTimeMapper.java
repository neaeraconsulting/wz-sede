package wyo.dot.conadmin.mappers;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Mapper;

@Slf4j
@Mapper(componentModel = "spring")
public abstract class DateTimeMapper {
  // YYYYMMDD - does not include timezone
  private static final DateTimeFormatter BASIC_ISO_DATE_NO_ZONE =
      new DateTimeFormatterBuilder()
          .parseCaseInsensitive()
          .appendValue(ChronoField.YEAR, 4)
          .appendValue(ChronoField.MONTH_OF_YEAR, 2)
          .appendValue(ChronoField.DAY_OF_MONTH, 2)
          .optionalStart()
          .parseLenient()
          .parseStrict()
          .toFormatter();
  // YYYY-MM-DD - does not include timezone
  private static final DateTimeFormatter ISO_DATE_NO_ZONE = DateTimeFormatter.ISO_LOCAL_DATE;

  public OffsetDateTime stringDateTimeToOffsetDateTime(String datetime) {
    if (datetime == null || datetime.isBlank()) {
      return null;
    }

    try {
      return OffsetDateTime.parse(datetime, BASIC_ISO_DATE_NO_ZONE);
    } catch (Exception e) {
      // Log exception for diagnostics and return null as a last resort
      log.trace("Failed to parse BASIC_ISO_DATE_NO_ZONE: {}", e.getMessage());
    }

    try {
      // Try parsing as full OffsetDateTime
      return OffsetDateTime.parse(datetime);
    } catch (Exception e) {
      // Log exception for diagnostics
      log.trace("Failed to parse date with explicit offset: {}", e.getMessage());
    }

    try {
      var localDate = LocalDate.parse(datetime, DateTimeFormatter.BASIC_ISO_DATE);
      return OffsetDateTime.of(localDate.atStartOfDay(), ZoneOffset.UTC); // Attach UTC Offset
    } catch (Exception e) {
      log.trace("Failed to parse with fallback: {}", e.getMessage());
    }

    // If all parsing fails, return null
    return null;
  }

  public LocalDate stringToLocalDate(String date) {
    if (date == null || date.isBlank()) {
      return null;
    }

    try {
      return LocalDate.parse(date, BASIC_ISO_DATE_NO_ZONE);
    } catch (Exception e) {
      log.trace("Failed to parse BASIC_ISO_DATE_NO_ZONE local date: {}", e.getMessage());
    }

    try {
      return LocalDate.parse(date, ISO_DATE_NO_ZONE);
    } catch (Exception e) {
      log.trace("Failed to parse ISO_DATE_NO_ZONE local date: {}", e.getMessage());
    }

    return null;
  }

  public String offsetDateTimeToString(OffsetDateTime dateTime) {
    if (dateTime == null) {
      return null;
    }
    // Map to formatted string like 20250210 (YYYYMMDD)
    return dateTime.format(BASIC_ISO_DATE_NO_ZONE);
  }

  public String localDateToString(LocalDate date) {
    if (date == null) {
      return null;
    }
    return date.format(BASIC_ISO_DATE_NO_ZONE);
  }
}
