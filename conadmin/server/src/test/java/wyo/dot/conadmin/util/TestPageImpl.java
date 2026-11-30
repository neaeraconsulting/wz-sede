package wyo.dot.conadmin.util;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * A test implementation of Spring Data's {@link PageImpl} that provides JSON deserialization support.
 * This class is designed for use in testing scenarios where pagination functionality is needed,
 * especially when deserializing JSON responses containing paged data.
 *
 * @param <T> the type of elements in this page
 */
public class TestPageImpl<T> extends PageImpl<T> {
  @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
  public TestPageImpl(
      @JsonProperty("content") List<T> content,
      @JsonProperty("number") int number,
      @JsonProperty("size") int size,
      @JsonProperty("totalElements") Long totalElements,
      @JsonProperty("pageable") JsonNode pageable,
      @JsonProperty("last") boolean last,
      @JsonProperty("totalPages") int totalPages,
      @JsonProperty("sort") JsonNode sort,
      @JsonProperty("numberOfElements") int numberOfElements) {
    super(content, PageRequest.of(number, 1), 10);
  }

  public TestPageImpl(List<T> content, Pageable pageable, long total) {
    super(content, pageable, total);
  }

  public TestPageImpl(List<T> content) {
    super(content);
  }

  public TestPageImpl() {
    super(new ArrayList<>());
  }
}
