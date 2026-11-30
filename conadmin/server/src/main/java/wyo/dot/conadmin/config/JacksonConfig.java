package wyo.dot.conadmin.config;

import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

  @Bean
  public Jackson2ObjectMapperBuilderCustomizer geoJsonMixin() {
    return builder -> {
      builder.mixIn(
          wyo.dot.conadmin.geo.Geometry.class, wyo.dot.conadmin.geo.GeometryJacksonMixin.class);
    };
  }
}
