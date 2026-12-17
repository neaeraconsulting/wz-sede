package com.wydot.message_generator.models.datahub;

import com.google.type.LatLng;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LatLngAndMilepost {
    private LatLng latLng;
    private double measure;
}
