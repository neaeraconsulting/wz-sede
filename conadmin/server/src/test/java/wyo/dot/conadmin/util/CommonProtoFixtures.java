package wyo.dot.conadmin.util;

import com.google.protobuf.Timestamp;
import com.google.type.Date;
import com.google.type.LatLng;
import com.google.type.TimeOfDay;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Set;
import net.datafaker.Faker;
import org.jetbrains.annotations.NotNull;
import wyo.dot.conadmin.geo.GeoJSONPoint;
import wyo.dot.protobuf.*;

public class CommonProtoFixtures {
  private static final Faker faker = new Faker();

  /**
   * Returns a randomly selected value from the given array of options, excluding the last element.
   * This method is useful for simulating a random choice from a subset of possible protobuf enum values.
   * The last element in the values returned by a protobuf enum is the `UNRECOGNIZED(-1)` option which is not a valid
   * enum for our test or production cases, so we exclude it for simplicity. The protobuf throws
   * `IllegalArgumentException("Can't get the number of an unknown enum value.")` for the UNRECOGNIZED case.
   *
   * @param <T> the type of the elements in the options array
   * @param options an array of options to select from
   * @return a randomly selected value from the input array, excluding the last element
   */
  public static <T> T fakeProtoEnum(T[] options) {
    return faker.options().option(Arrays.copyOfRange(options, 0, options.length - 1));
  }

  /**
   * Returns a randomly selected set of values from the given array of options, excluding the last element.
   * This method is useful for simulating a set of random choices from a subset of possible protobuf enum values.
   * The last element in the values returned by a protobuf enum is the `UNRECOGNIZED(-1)` option which is not a valid
   * enum for our test or production cases, so we exclude it for simplicity. The protobuf throws
   * `IllegalArgumentException("Can't get the number of an unknown enum value.")` for the UNRECOGNIZED case.
   *
   * @param <T> the type of the elements in the options array
   * @param options an array of options to select from
   * @return a randomly selected value from the input array, excluding the last element
   */
  public static <T> Set<T> fakeProtoEnumOpts(T[] options, int numOfOpts) {
    return faker.options().subset(numOfOpts, Arrays.copyOfRange(options, 0, options.length - 1));
  }

  /**
   * Constructs a {@link Timestamp} instance using the specified epoch seconds.
   * This method is useful for generating a protobuf timestamp object for testing purposes or defined
   * scenarios where a specific epoch timestamp is required.
   *
   * @param epochSeconds the number of seconds since the Unix epoch (00:00:00 UTC on 1 January 1970)
   *                     used to populate the {@code seconds} field of the resulting {@link Timestamp}.
   * @return a {@link Timestamp} object representing the specified epoch time.
   */
  public static Timestamp buildFakeTimestamp(long epochSeconds) {
    return Timestamp.newBuilder().setSeconds(epochSeconds).build();
  }

  /**
   * Constructs a {@link LatLng} instance from the provided {@link GeoJSONPoint} object.
   * This method converts the longitude and latitude values from the input point's coordinates
   * to populate the respective fields in the {@link LatLng} protobuf object.
   *
   * @param point the {@link GeoJSONPoint} object containing coordinate information.
   *              The coordinates should include two values - longitude as the first and latitude as the second.
   * @return a {@link LatLng} object representing the geographic coordinates.
   */
  public static @NotNull LatLng buildFakeLatLng(GeoJSONPoint point) {
    var lon = point.getCoordinates().getFirst().setScale(8, RoundingMode.UNNECESSARY);
    var lat = point.getCoordinates().getLast().setScale(8, RoundingMode.UNNECESSARY);
    return LatLng.newBuilder()
        .setLongitude(lon.doubleValue())
        .setLatitude(lat.doubleValue())
        .build();
  }

  /**
   * Constructs a {@link PointGeometry} object using fake data for testing purposes.
   * This method generates a synthetic {@link GeoJSONPoint} instance and converts it
   * into a {@link PointGeometry} instance by creating corresponding geographic
   * coordinate data.
   *
   * @return a {@link PointGeometry} instance populated with fake coordinate data.
   */
  public static @NotNull PointGeometry buildFakePointGeometry() {
    GeoJSONPoint point = GeoFixtures.buildFakePoint();
    var latLng = CommonProtoFixtures.buildFakeLatLng(point);
    return PointGeometry.newBuilder().setCoordinates(latLng).build();
  }

  /**
   * Constructs a {@link BoundingBox} with synthetic data for testing purposes.
   * This method generates a bounding box defined by two points: a lower-left
   * corner and an upper-right corner. These points are created using random
   * geographic data, ensuring the resulting bounding box is valid and fits
   * within realistic geographic constraints.
   *
   * @return a {@link BoundingBox} instance populated with randomly generated
   *         lower-left and upper-right coordinates.
   */
  public static @NotNull BoundingBox buildFakeBoundingBox() {
    BoundingBox.Builder builder = BoundingBox.newBuilder();
    LatLng lowerBounds = CommonProtoFixtures.buildFakeLatLng(GeoFixtures.buildFakePoint());
    LatLng upperBounds = updateCoordinates(lowerBounds, faker.number().numberBetween(0.01, 0.5));
    builder.setLowerLeft(lowerBounds);
    builder.setUpperRight(upperBounds);
    return builder.build();
  }

  public static LineStringGeometry buildFakeLineStringGeometry(int points) {
    var builder = LineStringGeometry.newBuilder();
    var coordinates = PointArray.newBuilder();
    var anchor = buildFakePointGeometry().getCoordinates();
    coordinates.addCoordinates(anchor);
    for (int i = 0; i < points; i++) {
      coordinates.addCoordinates(
          updateCoordinates(anchor, faker.number().numberBetween(0.01, 0.5)));
    }
    builder.setCoordinates(coordinates);
    return builder.build();
  }

  /**
   * Updates the given geographic coordinates by ensuring they are represented
   * with a precision of up to 8 decimal places to align with DB precision.
   *
   * @param anchor the existing {@link LatLng} object containing latitude and longitude values
   * @param v an additional parameter that is currently unused in this implementation
   * @return a new {@link LatLng} object with the updated latitude and longitude values
   */
  private static LatLng updateCoordinates(LatLng anchor, double v) {
    var lat = BigDecimal.valueOf(anchor.getLatitude()).setScale(8, RoundingMode.UNNECESSARY);
    var lng = BigDecimal.valueOf(anchor.getLongitude()).setScale(8, RoundingMode.UNNECESSARY);
    return LatLng.newBuilder()
        .setLatitude(lat.doubleValue())
        .setLongitude(lng.doubleValue())
        .build();
  }

  public static PolygonGeometry buildFakePolygonGeometry() {
    // A valid polygon must:
    // 1. Have at least 4 coordinate pairs in the outer ring
    // 2. The first and last coordinate pairs must be identical (closed ring)
    // 3. Be wound in the correct direction (typically counter-clockwise for the outer ring)
    var builder = PolygonGeometry.newBuilder();

    // Create the outer ring (exterior boundary)
    var outerRing = PointArray.newBuilder();

    // Start with an anchor point
    var anchor = buildFakePointGeometry().getCoordinates();
    var startLat = anchor.getLatitude();
    var startLng = anchor.getLongitude();

    // Create a simple rectangular polygon (counter-clockwise winding)
    // Bottom-left (anchor point)
    outerRing.addCoordinates(LatLng.newBuilder().setLatitude(startLat).setLongitude(startLng));

    // Bottom-right
    outerRing.addCoordinates(updateCoordinates(anchor, faker.number().randomDouble(3, 1, 3)));

    // Top-right
    outerRing.addCoordinates(updateCoordinates(anchor, faker.number().randomDouble(3, 1, 3)));

    // Top-left
    outerRing.addCoordinates(updateCoordinates(anchor, faker.number().randomDouble(3, 1, 3)));

    // Close the ring by repeating the first point
    outerRing.addCoordinates(LatLng.newBuilder().setLatitude(startLat).setLongitude(startLng));

    return builder.setCoordinates(outerRing).build();
  }

  public static EventRecurrence buildFakeEventRecurrence() {
    return EventRecurrence.newBuilder()
        .setStartTime(buildRandomTimeOfDay())
        .setEndTime(buildRandomTimeOfDay())
        .setStartDate(buildRandomDate())
        .setEndDate(buildRandomDate())
        .build();
  }

  public static Date buildRandomDate() {
    var fakeValidLocalDate = faker.timeAndDate().birthday();
    return Date.newBuilder()
        .setYear(fakeValidLocalDate.getYear())
        .setMonth(fakeValidLocalDate.getMonthValue())
        .setDay(fakeValidLocalDate.getDayOfMonth())
        .build();
  }

  public static TimeOfDay buildRandomTimeOfDay() {
    return TimeOfDay.newBuilder()
        .setHours(faker.number().numberBetween(0, 23))
        .setMinutes(faker.number().numberBetween(0, 59))
        .setSeconds(faker.number().numberBetween(0, 59))
        .setNanos(faker.number().numberBetween(0, 999999999))
        .build();
  }

  public static ContactInfo buildFakeContactInfo() {
    return ContactInfo.newBuilder()
        .setEmail(faker.internet().emailAddress())
        .setFirstName(faker.name().firstName())
        .setLastName(faker.name().lastName())
        .setPhoneNumber(buildFakePhoneNumber())
        .build();
  }

  private static PhoneNumber buildFakePhoneNumber() {
    return PhoneNumber.newBuilder()
        .setNumber(faker.phoneNumber().phoneNumberNational())
        .setAreaCode(faker.number().numberBetween(100, 999))
        .setCountryCode(faker.number().numberBetween(1, 99))
        .build();
  }
}
