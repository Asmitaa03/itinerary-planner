package org.vaadin.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for place details from OpenTripMap xid endpoint.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenTripMapPlaceDetails {

    private String xid;
    private String name;
    private String kinds;

    @JsonProperty("wikipedia_extract")
    private WikipediaExtract wikipediaExtract;

    @JsonProperty("image")
    private String image;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class WikipediaExtract {
        private String title;
        private String text;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

    public String getXid() { return xid; }
    public void setXid(String xid) { this.xid = xid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getKinds() { return kinds; }
    public void setKinds(String kinds) { this.kinds = kinds; }
    public WikipediaExtract getWikipediaExtract() { return wikipediaExtract; }
    public void setWikipediaExtract(WikipediaExtract wikipediaExtract) { this.wikipediaExtract = wikipediaExtract; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
}
