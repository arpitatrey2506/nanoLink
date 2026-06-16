package com.project.nanoLink.controller;

import com.project.nanoLink.model.UrlMapping;
import com.project.nanoLink.service.UrlShorteningService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
public class UrlController {

    @Autowired
    private UrlShorteningService urlShorteningService;

    @PostMapping("/api/shorten")
    public ResponseEntity<UrlMapping> shorten(@RequestBody ShortenRequest request) {
        UrlMapping mapping = urlShorteningService.shortenUrl(request.longUrl());
        return ResponseEntity.ok(mapping);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            @RequestHeader(value = "Referer", required = false) String referrer,
            HttpServletRequest request) {

        Optional<UrlMapping> mappingOpt = urlShorteningService.getOriginalUrl(shortCode);

        if (mappingOpt.isPresent()) {
            UrlMapping mapping = mappingOpt.get();

            // 1. Get client IP Address
            String ipAddress = request.getRemoteAddr();

            // 2. Record the click details in the database
            urlShorteningService.recordClick(mapping, ipAddress, userAgent, referrer);

            // 3. Perform the redirect
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(mapping.getLongUrl()))
                    .build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Endpoint to fetch analytics for a short code
    @GetMapping("/api/analytics/{shortCode}")
    public ResponseEntity<?> getAnalytics(@PathVariable String shortCode) {
        try {
            UrlShorteningService.AnalyticsDto analytics = urlShorteningService.getAnalytics(shortCode);
            return ResponseEntity.ok(analytics);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    public record ShortenRequest(String longUrl) {}
}