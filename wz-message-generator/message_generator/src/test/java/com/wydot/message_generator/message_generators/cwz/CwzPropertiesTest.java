package com.wydot.message_generator.message_generators.cwz;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

class CwzPropertiesTest {
    @Test
    void bindsAlternatingGenerationAndDisabledRoadEventIds() {
        MapConfigurationPropertySource propertySource = new MapConfigurationPropertySource(Map.of(
                "message-generation.cwz.alternating-event-generation-enabled", "false",
                "message-generation.cwz.disabled-road-event-ids", "1001,2002",
                "message-generation.cwz.disabled-alternating-road-event-ids", "3003,4004"));

        CwzProperties properties = new Binder(propertySource)
                .bind("message-generation.cwz", Bindable.of(CwzProperties.class))
                .get();

        assertThat(properties.isAlternatingEventGenerationEnabled()).isFalse();
        assertThat(properties.getDisabledRoadEventIds()).containsExactly(1001L, 2002L);
        assertThat(properties.getDisabledAlternatingRoadEventIds()).containsExactly(3003L, 4004L);
    }

    @Test
    void treatsAnEmptyDisabledRoadEventIdSettingAsNoExclusions() {
        MapConfigurationPropertySource propertySource = new MapConfigurationPropertySource(Map.of(
                "message-generation.cwz.disabled-road-event-ids", "",
                "message-generation.cwz.disabled-alternating-road-event-ids", ""));

        CwzProperties properties = new Binder(propertySource)
                .bind("message-generation.cwz", Bindable.of(CwzProperties.class))
                .get();

        assertThat(properties.isAlternatingEventGenerationEnabled()).isTrue();
        assertThat(properties.getDisabledRoadEventIds()).isEmpty();
        assertThat(properties.getDisabledAlternatingRoadEventIds()).isEmpty();
    }
}
