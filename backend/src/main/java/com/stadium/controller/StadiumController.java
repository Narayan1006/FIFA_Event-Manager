package com.stadium.controller;

import com.stadium.dto.StadiumStatus;
import com.stadium.service.StadiumContextService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for stadium operational data.
 *
 * <p>Provides endpoints for the frontend dashboard to display current venue
 * status, crowd levels, transport info, and the list of FIFA World Cup 2026
 * host venues.</p>
 */
@RestController
@RequestMapping("/api/stadium")
public class StadiumController {

    private static final Logger log = LoggerFactory.getLogger(StadiumController.class);

    private final StadiumContextService contextService;

    public StadiumController(StadiumContextService contextService) {
        this.contextService = contextService;
    }


    /**
     * Returns the current operational status of the primary venue.
     *
     * @return StadiumStatus with crowd levels, gate status, and transport info
     */
    @GetMapping("/status")
    public ResponseEntity<StadiumStatus> getStatus() {
        log.debug("Stadium status requested");
        return ResponseEntity.ok(contextService.getCurrentStatus());
    }

    /**
     * Returns the list of all FIFA World Cup 2026 host venues.
     *
     * @return list of venue information maps
     */
    @GetMapping("/venues")
    public ResponseEntity<List<Map<String, Object>>> getVenues() {
        log.debug("Venues list requested");
        return ResponseEntity.ok(contextService.getAllVenues());
    }
}
