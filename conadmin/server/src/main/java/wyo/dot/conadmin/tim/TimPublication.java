package wyo.dot.conadmin.tim;

import wyo.dot.conadmin.road_event.repo.RoadEventDbo;
import wyo.dot.conadmin.road_event.repo.WorkZoneType;

/** Application data for a publisher to map into its own delivery contract. */
public record TimPublication(
    RoadEventDbo roadEvent, Integer projectKey, WorkZoneType workZoneType) {}
