package com.stadium.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO representing the current operational status of a stadium venue.
 * Contains simulated real-time data for crowd density, gates, and transport.
 */
public class StadiumStatus {

    /** Name of the stadium venue */
    private String venueName;

    /** City where the venue is located */
    private String city;

    /** Total seating capacity */
    private int capacity;

    /** Current occupancy percentage (0-100) */
    private int crowdLevel;

    /** Crowd density label: LOW, MODERATE, HIGH, CRITICAL */
    private String crowdDensity;

    /** Status of each gate: OPEN, CLOSED, CONGESTED */
    private Map<String, String> gateStatus;

    /** Transport availability: status by transport type */
    private Map<String, String> transportStatus;

    /** Current sustainability metrics */
    private SustainabilityMetrics sustainability;

    /** Active alerts for the venue */
    private List<String> activeAlerts;

    /** Accessibility services available */
    private List<String> accessibilityServices;

    // ── Getters & Setters ───────────────────────────────────────────────────
    public String getVenueName() { return venueName; }
    public void setVenueName(String v) { this.venueName = v; }
    public String getCity() { return city; }
    public void setCity(String c) { this.city = c; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int c) { this.capacity = c; }
    public int getCrowdLevel() { return crowdLevel; }
    public void setCrowdLevel(int c) { this.crowdLevel = c; }
    public String getCrowdDensity() { return crowdDensity; }
    public void setCrowdDensity(String c) { this.crowdDensity = c; }
    public Map<String, String> getGateStatus() { return gateStatus; }
    public void setGateStatus(Map<String, String> g) { this.gateStatus = g; }
    public Map<String, String> getTransportStatus() { return transportStatus; }
    public void setTransportStatus(Map<String, String> t) { this.transportStatus = t; }
    public SustainabilityMetrics getSustainability() { return sustainability; }
    public void setSustainability(SustainabilityMetrics s) { this.sustainability = s; }
    public List<String> getActiveAlerts() { return activeAlerts; }
    public void setActiveAlerts(List<String> a) { this.activeAlerts = a; }
    public List<String> getAccessibilityServices() { return accessibilityServices; }
    public void setAccessibilityServices(List<String> a) { this.accessibilityServices = a; }

    /** Builder pattern */
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private final StadiumStatus obj = new StadiumStatus();
        public Builder venueName(String v) { obj.venueName = v; return this; }
        public Builder city(String v) { obj.city = v; return this; }
        public Builder capacity(int v) { obj.capacity = v; return this; }
        public Builder crowdLevel(int v) { obj.crowdLevel = v; return this; }
        public Builder crowdDensity(String v) { obj.crowdDensity = v; return this; }
        public Builder gateStatus(Map<String, String> v) { obj.gateStatus = v; return this; }
        public Builder transportStatus(Map<String, String> v) { obj.transportStatus = v; return this; }
        public Builder sustainability(SustainabilityMetrics v) { obj.sustainability = v; return this; }
        public Builder activeAlerts(List<String> v) { obj.activeAlerts = v; return this; }
        public Builder accessibilityServices(List<String> v) { obj.accessibilityServices = v; return this; }
        public StadiumStatus build() { return obj; }
    }

    /**
     * Nested DTO for sustainability metrics.
     */
    public static class SustainabilityMetrics {
        private int recycleBinsFull;
        private String solarPowerStatus;
        private String waterConservationStatus;
        private int carbonOffsetTonnes;

        public int getRecycleBinsFull() { return recycleBinsFull; }
        public String getSolarPowerStatus() { return solarPowerStatus; }
        public String getWaterConservationStatus() { return waterConservationStatus; }
        public int getCarbonOffsetTonnes() { return carbonOffsetTonnes; }

        public static Builder builder() { return new Builder(); }
        public static class Builder {
            private final SustainabilityMetrics obj = new SustainabilityMetrics();
            public Builder recycleBinsFull(int v) { obj.recycleBinsFull = v; return this; }
            public Builder solarPowerStatus(String v) { obj.solarPowerStatus = v; return this; }
            public Builder waterConservationStatus(String v) { obj.waterConservationStatus = v; return this; }
            public Builder carbonOffsetTonnes(int v) { obj.carbonOffsetTonnes = v; return this; }
            public SustainabilityMetrics build() { return obj; }
        }
    }
}
