package com.wydot.wz_datahub.api.controllers;

import com.wydot.wz_datahub.api.mobile_app.MobileAppProperties;
import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("app")
@RequiredArgsConstructor
public class MobileAppController {
    private final MobileAppProperties mobileAppProperties;

    @GetMapping(value = "/mapbox-token", produces = MediaType.TEXT_PLAIN_VALUE)
    @PreAuthorize("hasRole('ROLE_ADMIN') || hasRole('ROLE_USER')")
    public ResponseEntity<String> getMapboxToken() {
        String accessToken = mobileAppProperties.getMapboxAccessToken();
        if (accessToken == null || accessToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Mapbox access token is not configured");
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(accessToken);
    }
}
