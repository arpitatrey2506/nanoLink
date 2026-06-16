package com.project.nanoLink.service;

import com.project.nanoLink.model.ClickAnalytic;
import com.project.nanoLink.model.UrlMapping;
import com.project.nanoLink.repository.ClickAnalyticRepository;
import com.project.nanoLink.repository.UrlMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class UrlShorteningService {

    @Autowired
    private UrlMappingRepository urlMappingRepository;

    @Autowired
    private ClickAnalyticRepository clickAnalyticRepository;

    private Random random = new Random();
    private String characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public UrlMapping shortenUrl(String longUrl) {
        String shortCode = generateUniqueShortCode();

        UrlMapping urlMapping = new UrlMapping();
        urlMapping.setLongUrl(longUrl);
        urlMapping.setShortCode(shortCode);
        urlMapping.setCreatedAt(LocalDateTime.now());

        return urlMappingRepository.save(urlMapping);
    }

    public Optional<UrlMapping> getOriginalUrl(String shortCode) {
        return urlMappingRepository.findByShortCode(shortCode);
    }

    // Method to save click details
    public void recordClick(UrlMapping urlMapping, String ipAddress, String userAgent, String referrer) {
        ClickAnalytic click = new ClickAnalytic();
        click.setUrlMapping(urlMapping);
        click.setClickedAt(LocalDateTime.now());
        click.setIpAddress(ipAddress);
        click.setUserAgent(userAgent);
        click.setReferrer(referrer);

        clickAnalyticRepository.save(click);
    }

    // Method to fetch analytics for a short code
    public AnalyticsDto getAnalytics(String shortCode) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Short code not found"));

        List<ClickAnalytic> clicks = clickAnalyticRepository.findByUrlMapping(mapping);

        // Map database entities to simple Java records
        List<ClickDto> clickDtos = clicks.stream()
                .map(c -> new ClickDto(
                        c.getClickedAt().toString(),
                        c.getIpAddress(),
                        c.getUserAgent(),
                        c.getReferrer()
                ))
                .toList();

        return new AnalyticsDto(clickDtos.size(), clickDtos);
    }

    private String generateUniqueShortCode() {
        String code = "";
        boolean isTaken = true;

        while (isTaken) {
            code = "";
            for (int i = 0; i < 6; i++) {
                int randomIndex = random.nextInt(characters.length());
                code += characters.charAt(randomIndex);
            }
            isTaken = urlMappingRepository.existsByShortCode(code);
        }

        return code;
    }

    // Simple records to hold data for JSON responses
    public record AnalyticsDto(int totalClicks, List<ClickDto> clicks) {}
    public record ClickDto(String clickedAt, String ipAddress, String userAgent, String referrer) {}
}