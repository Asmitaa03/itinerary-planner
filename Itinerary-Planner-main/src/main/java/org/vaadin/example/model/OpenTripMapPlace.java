package org.vaadin.example.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for a place returned by OpenTripMap radius endpoint.
 * @see <a href="https://opentripmap.io/product">OpenTripMap API</a>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenTripMapPlace {

    private String xid;
    private String name;
    @JsonProperty("kinds")
    @JsonAlias("kind")
    private String kinds;
    private Double rate;
    private Double dist;
    private Point point;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Point {
        @JsonProperty("lon")
        private Double lon;
        @JsonProperty("lat")
        private Double lat;

        public Double getLon() { return lon; }
        public void setLon(Double lon) { this.lon = lon; }
        public Double getLat() { return lat; }
        public void setLat(Double lat) { this.lat = lat; }
    }

    public String getXid() { return xid; }
    public void setXid(String xid) { this.xid = xid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getKinds() { return kinds; }
    public void setKinds(String kinds) { this.kinds = kinds; }
    public Double getRate() { return rate; }
    public void setRate(Double rate) { this.rate = rate; }
    public Double getDist() { return dist; }
    public void setDist(Double dist) { this.dist = dist; }
    public Point getPoint() { return point; }
    public void setPoint(Point point) { this.point = point; }
}
