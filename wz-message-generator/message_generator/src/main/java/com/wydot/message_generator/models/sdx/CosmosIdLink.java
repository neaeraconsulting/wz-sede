package com.wydot.message_generator.models.sdx;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class CosmosIdLink {
    private String cosmosId;
    private Long roadEventId;
    private boolean oppositeDirection;
    private List<String> featureIds = new ArrayList<>();

    public CosmosIdLink(String cosmosId, Long roadEventId) {
        this(cosmosId, roadEventId, false, List.of());
    }

    public CosmosIdLink(String cosmosId, Long roadEventId, boolean oppositeDirection) {
        this(cosmosId, roadEventId, oppositeDirection, List.of());
    }

    public CosmosIdLink(String cosmosId, Long roadEventId, boolean oppositeDirection, List<String> featureIds) {
        this.cosmosId = cosmosId;
        this.roadEventId = roadEventId;
        this.oppositeDirection = oppositeDirection;
        this.featureIds = new ArrayList<>(featureIds);
    }
}
