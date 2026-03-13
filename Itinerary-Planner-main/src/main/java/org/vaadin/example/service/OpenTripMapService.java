package org.vaadin.example.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.vaadin.example.model.OpenTripMapPlace;
import org.vaadin.example.model.OpenTripMapPlaceDetails;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Integrates with OpenTripMap API for live points-of-interest (POI) data.
 * Get a free API key at https://opentripmap.io/product
 */
@Service
public class OpenTripMapService {

    private static final int DEFAULT_RADIUS_METRES = 5000;
    private static final int DEFAULT_LIMIT = 15;

    @Value("${opentripmap.api.key:}")
    private String apiKey;

    @Value("${opentripmap.api.base-url:https://api.opentripmap.com/0.1/en/places}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /** Approximate coordinates for Indian destinations (lat, lon) for radius search. */
    private static final Map<String, double[]> DESTINATION_COORDINATES = Map.ofEntries(
            Map.entry("goa", new double[]{15.2993, 74.1240}),
            Map.entry("manali", new double[]{32.2396, 77.1887}),
            Map.entry("jaipur", new double[]{26.9124, 75.7873}),
            Map.entry("rishikesh", new double[]{30.0869, 78.2676}),
            Map.entry("agra", new double[]{27.1767, 78.0081}),
            Map.entry("udaipur", new double[]{24.5854, 73.7125}),
            Map.entry("darjeeling", new double[]{27.0410, 88.2663}),
            Map.entry("kolkata", new double[]{22.5726, 88.3639}),
            Map.entry("varanasi", new double[]{25.3176, 82.9739}),
            Map.entry("mumbai", new double[]{19.0760, 72.8777}),
            Map.entry("delhi", new double[]{28.7041, 77.1025}),
            Map.entry("chennai", new double[]{13.0827, 80.2707}),
            Map.entry("bangalore", new double[]{12.9716, 77.5946}),
            Map.entry("kochi", new double[]{9.9312, 76.2673}),
            Map.entry("leh", new double[]{34.1526, 77.5771}),
            Map.entry("ladakh", new double[]{34.1526, 77.5771}),
            Map.entry("pondicherry", new double[]{11.9416, 79.8083}),
            Map.entry("shimla", new double[]{31.1048, 77.1734}),
            Map.entry("ooty", new double[]{11.4102, 76.6950}),
            Map.entry("coorg", new double[]{12.3375, 75.8069})
    );

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * Returns (lat, lon) for a destination name, or empty if unknown.
     */
    public Optional<double[]> getCoordinatesForDestination(String destinationName) {
        if (destinationName == null || destinationName.isBlank()) {
            return Optional.empty();
        }
        String key = destinationName.trim().toLowerCase().replaceAll("\\s+", " ");
        if (key.contains(" ")) {
            key = key.split(" ")[0];
        }
        for (Map.Entry<String, double[]> e : DESTINATION_COORDINATES.entrySet()) {
            if (key.contains(e.getKey()) || e.getKey().contains(key)) {
                return Optional.of(e.getValue());
            }
        }
        return Optional.ofNullable(DESTINATION_COORDINATES.get(key));
    }

    /**
     * Fetches places within radius of the given coordinates. Returns empty list if not configured or on error.
     */
    public List<OpenTripMapPlace> getPlacesInRadius(double lat, double lon, int radiusMetres, int limit) {
        if (!isConfigured()) {
            return Collections.emptyList();
        }
        String url = baseUrl + "/radius?radius=" + radiusMetres + "&lon=" + lon + "&lat=" + lat
                + "&limit=" + limit + "&apikey=" + apiKey.trim() + "&format=json";
        try {
            ResponseEntity<List<OpenTripMapPlace>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );
            return response.getBody() != null ? response.getBody() : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<OpenTripMapPlace> getPlacesInRadius(double lat, double lon) {
        return getPlacesInRadius(lat, lon, DEFAULT_RADIUS_METRES, DEFAULT_LIMIT);
    }

    /**
     * Fetches place details by OpenTripMap xid. Returns empty if not configured or on error.
     */
    public Optional<OpenTripMapPlaceDetails> getPlaceDetails(String xid) {
        if (!isConfigured() || xid == null || xid.isBlank()) {
            return Optional.empty();
        }
        String url = baseUrl + "/xid/" + xid + "?apikey=" + apiKey.trim();
        try {
            OpenTripMapPlaceDetails details = restTemplate.getForObject(url, OpenTripMapPlaceDetails.class);
            return Optional.ofNullable(details);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
