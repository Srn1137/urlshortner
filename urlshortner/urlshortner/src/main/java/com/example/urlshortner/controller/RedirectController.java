package com.example.urlshortner.controller;

import com.example.urlshortner.service.UrlMappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class RedirectController {

    private final UrlMappingService service;

    public RedirectController(UrlMappingService service) {
        this.service = service;
    }

    @GetMapping("/s/{shortCode}")
    public ResponseEntity<?> redirect(@PathVariable String shortCode) {
        return service.incrementAccessCount(shortCode)
                .map(mapping -> ResponseEntity.status(302)
                        .header("Location", mapping.getOriginalUrl())
                        .build())
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
