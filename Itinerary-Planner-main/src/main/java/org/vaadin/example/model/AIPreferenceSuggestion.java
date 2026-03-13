package org.vaadin.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for AI-suggested trip preferences (parsed from LLM JSON response).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AIPreferenceSuggestion {

    @JsonProperty("minBudget")
    private Integer minBudget;

    @JsonProperty("maxBudget")
    private Integer maxBudget;

    @JsonProperty("days")
    private Integer days;

    @JsonProperty("accommodationType")
    private String accommodationType;

    @JsonProperty("destination")
    private String destination;

    public AIPreferenceSuggestion() {}

    public Integer getMinBudget() {
        return minBudget;
    }

    public void setMinBudget(Integer minBudget) {
        this.minBudget = minBudget;
    }

    public Integer getMaxBudget() {
        return maxBudget;
    }

    public void setMaxBudget(Integer maxBudget) {
        this.maxBudget = maxBudget;
    }

    public Integer getDays() {
        return days;
    }

    public void setDays(Integer days) {
        this.days = days;
    }

    public String getAccommodationType() {
        return accommodationType;
    }

    public void setAccommodationType(String accommodationType) {
        this.accommodationType = accommodationType;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }
}
