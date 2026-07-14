package com.stadium.service;

import com.stadium.dto.StadiumStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service that provides stadium context data.
 *
 * <p>In a production system, this would fetch real-time data from IoT sensors,
 * ticketing systems, and transport APIs. For this demo, it returns realistic
 * simulated data that changes dynamically.</p>
 */
@Service
public class StadiumContextService {

    private static final Logger log = LoggerFactory.getLogger(StadiumContextService.class);

    /** List of FIFA World Cup 2026 host venues */

    private static final List<Map<String, Object>> VENUES = List.of(
        Map.of("name", "MetLife Stadium", "city", "New York/New Jersey", "capacity", 82500),
        Map.of("name", "AT&T Stadium", "city", "Dallas", "capacity", 80000),
        Map.of("name", "SoFi Stadium", "city", "Los Angeles", "capacity", 70240),
        Map.of("name", "Levi's Stadium", "city", "San Francisco Bay Area", "capacity", 68500),
        Map.of("name", "Arrowhead Stadium", "city", "Kansas City", "capacity", 76416),
        Map.of("name", "Hard Rock Stadium", "city", "Miami", "capacity", 65326),
        Map.of("name", "Lincoln Financial Field", "city", "Philadelphia", "capacity", 69796),
        Map.of("name", "Gillette Stadium", "city", "Boston", "capacity", 65878),
        Map.of("name", "Estadio Akron", "city", "Guadalajara, Mexico", "capacity", 49850),
        Map.of("name", "Estadio Azteca", "city", "Mexico City, Mexico", "capacity", 87523),
        Map.of("name", "BC Place", "city", "Vancouver, Canada", "capacity", 54500),
        Map.of("name", "BMO Field", "city", "Toronto, Canada", "capacity", 45736)
    );

    /**
     * Returns the current status of the primary venue (MetLife Stadium).
     * Simulates dynamic crowd levels based on current time.
     *
     * @return StadiumStatus with live-like operational data
     */
    public StadiumStatus getCurrentStatus() {
        int crowdLevel = simulateCrowdLevel();
        String crowdDensity = classifyCrowdDensity(crowdLevel);

        return StadiumStatus.builder()
                .venueName("MetLife Stadium")
                .city("New York/New Jersey")
                .capacity(82500)
                .crowdLevel(crowdLevel)
                .crowdDensity(crowdDensity)
                .gateStatus(buildGateStatus(crowdLevel))
                .transportStatus(buildTransportStatus())
                .sustainability(buildSustainabilityMetrics())
                .activeAlerts(buildActiveAlerts(crowdLevel))
                .accessibilityServices(buildAccessibilityServices())
                .build();
    }

    /**
     * Returns all FIFA World Cup 2026 host venues.
     *
     * @return list of venue information maps
     */
    public List<Map<String, Object>> getAllVenues() {
        return VENUES;
    }

    /**
     * Builds a context string for injecting into the Gemini AI prompt.
     *
     * @param status the current stadium status
     * @return formatted context string
     */
    public String buildContextString(StadiumStatus status) {
        return String.format(
            "Venue: %s, %s | Capacity: %,d | Current crowd: %d%% (%s) | " +
            "Gate A: %s, Gate B: %s, Gate C: %s, Gate D: %s | " +
            "Metro: %s | Shuttle: %s | Parking: %s | " +
            "Solar power: %s | Active alerts: %s",
            status.getVenueName(),
            status.getCity(),
            status.getCapacity(),
            status.getCrowdLevel(),
            status.getCrowdDensity(),
            status.getGateStatus().getOrDefault("A", "OPEN"),
            status.getGateStatus().getOrDefault("B", "OPEN"),
            status.getGateStatus().getOrDefault("C", "OPEN"),
            status.getGateStatus().getOrDefault("D", "OPEN"),
            status.getTransportStatus().getOrDefault("Metro", "Running"),
            status.getTransportStatus().getOrDefault("Shuttle", "Running"),
            status.getTransportStatus().getOrDefault("Parking", "Available"),
            status.getSustainability().getSolarPowerStatus(),
            String.join(", ", status.getActiveAlerts())
        );
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /** Simulates crowd level based on time of day (matches would draw more) */
    private int simulateCrowdLevel() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        // Peak hours 18-22 (match time), lower in morning
        if (hour >= 18 && hour <= 22) return 75 + new Random().nextInt(20);
        if (hour >= 14 && hour <= 18) return 45 + new Random().nextInt(25);
        return 15 + new Random().nextInt(20);
    }

    private String classifyCrowdDensity(int level) {
        if (level >= 85) return "CRITICAL";
        if (level >= 65) return "HIGH";
        if (level >= 35) return "MODERATE";
        return "LOW";
    }

    private Map<String, String> buildGateStatus(int crowdLevel) {
        Map<String, String> gates = new LinkedHashMap<>();
        gates.put("A", crowdLevel > 80 ? "CONGESTED" : "OPEN");
        gates.put("B", "OPEN");
        gates.put("C", crowdLevel > 85 ? "CONGESTED" : "OPEN");
        gates.put("D", "OPEN");
        gates.put("E", crowdLevel > 90 ? "CLOSED" : "OPEN");
        gates.put("F", "OPEN");
        return gates;
    }

    private Map<String, String> buildTransportStatus() {
        Map<String, String> transport = new LinkedHashMap<>();
        transport.put("Metro", "Running on schedule");
        transport.put("Shuttle", "Running every 10 minutes");
        transport.put("Parking", "Lot A full, Lot B-D available");
        transport.put("Taxi/Rideshare", "High demand - 15-25 min wait");
        transport.put("Accessible Transport", "Available at Gate A");
        return transport;
    }

    private StadiumStatus.SustainabilityMetrics buildSustainabilityMetrics() {
        return StadiumStatus.SustainabilityMetrics.builder()
                .recycleBinsFull(42)
                .solarPowerStatus("Active - generating 1.2MW")
                .waterConservationStatus("Recycling 80% of grey water")
                .carbonOffsetTonnes(120)
                .build();
    }

    private List<String> buildActiveAlerts(int crowdLevel) {
        List<String> alerts = new ArrayList<>();
        if (crowdLevel > 80) alerts.add("High crowd density at main entrance - use Gate B or D");
        if (crowdLevel > 90) alerts.add("Critical: Emergency routes active - follow staff guidance");
        alerts.add("Hydration stations available at all concourses");
        return alerts;
    }

    private List<String> buildAccessibilityServices() {
        return List.of(
            "Wheelchair accessible seating - Sections 101, 202, 315",
            "Sign language interpreters available at Info Desk",
            "Audio description headsets at Gate A",
            "Accessible restrooms on all levels",
            "Dedicated drop-off zone at Gate A (north side)"
        );
    }
}
