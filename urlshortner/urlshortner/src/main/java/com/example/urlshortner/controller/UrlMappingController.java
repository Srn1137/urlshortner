package com.example.urlshortner.controller;

import com.example.urlshortner.domain.UrlMapping;
import com.example.urlshortner.service.UrlMappingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
@RestController
@RequestMapping("/api/v1/urls")
public class UrlMappingController {

    private final UrlMappingService service;

    public UrlMappingController(UrlMappingService service) {
        this.service = service;
    }

    // ------------------ CREATE ------------------
    @PostMapping
    public ResponseEntity<?> createShortUrl(@RequestBody @Valid Map<String, @NotBlank String> body) {
        String originalUrl = body.get("url");
        if (originalUrl == null || originalUrl.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "URL must not be empty"));
        }

        UrlMapping mapping = service.createShortUrl(originalUrl);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "shortCode", mapping.getShortCode(),
                        "shortUrl", "http://localhost:8080/s/" + mapping.getShortCode(),
                        "originalUrl", mapping.getOriginalUrl()
                )
        );
    }

    // ------------------ RETRIEVE ------------------
    @GetMapping("/{shortCode}")
    public ResponseEntity<?> getOriginalUrl(@PathVariable String shortCode) {
        Optional<UrlMapping> mapping = service.getByShortCode(shortCode);
        return mapping.<ResponseEntity<?>>map(m ->
                ResponseEntity.ok(Map.of(
                        "shortCode", m.getShortCode(),
                        "originalUrl", m.getOriginalUrl()
                ))
        ).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Short URL not found")));
    }

    // ------------------ UPDATE ------------------
    @PutMapping("/{shortCode}")
    public ResponseEntity<?> updateUrl(@PathVariable String shortCode,
                                       @RequestBody @Valid Map<String, @NotBlank String> body) {
        String newUrl = body.get("newUrl");
        if (newUrl == null || newUrl.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "newUrl must not be empty"));
        }

        Optional<UrlMapping> updated = service.updateUrl(shortCode, newUrl);
        return updated.<ResponseEntity<?>>map(m ->
                ResponseEntity.ok(Map.of(
                        "shortCode", m.getShortCode(),
                        "originalUrl", m.getOriginalUrl()
                ))
        ).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Short URL not found")));
    }

    // ------------------ DELETE ------------------
    @DeleteMapping("/{shortCode}")
    public ResponseEntity<?> deleteUrl(@PathVariable String shortCode) {
        boolean deleted = service.deleteUrl(shortCode);
        if (deleted) {
            return ResponseEntity.ok(Map.of("message", "Short URL deleted successfully"));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Short URL not found"));
        }
    }

    // ------------------ STATISTICS ------------------
    @GetMapping("/{shortCode}/stats")
    public ResponseEntity<?> getStats(@PathVariable String shortCode) {
        Optional<UrlMapping> mapping = service.getByShortCode(shortCode);
        return mapping.<ResponseEntity<?>>map(m ->
                ResponseEntity.ok(Map.of(
                        "shortCode", m.getShortCode(),
                        "originalUrl", m.getOriginalUrl(),
                        "accessCount", m.getAccessCount()
                ))
        ).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Short URL not found")));
    }
}
