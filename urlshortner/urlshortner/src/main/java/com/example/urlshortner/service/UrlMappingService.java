package com.example.urlshortner.service;

import com.example.urlshortner.domain.UrlMapping;
import com.example.urlshortner.repository.UrlMappingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class UrlMappingService {

    private final UrlMappingRepository repository;
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;

    public UrlMappingService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    /**
     * Generate a random short code (Base62 style).
     */
    private String generateShortCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    /**
     * Create and save a new short URL mapping.
     */
    public UrlMapping createShortUrl(String originalUrl) {
        String code;
        do {
            code = generateShortCode();
        } while (repository.findByShortCode(code).isPresent()); // ensure uniqueness

        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode(code);
        mapping.setOriginalUrl(originalUrl);
        mapping.setCreatedAt(LocalDateTime.now());
        mapping.setUpdatedAt(LocalDateTime.now());
        return repository.save(mapping);
    }

    /**
     * Retrieve mapping by short code.
     */
    public Optional<UrlMapping> getByShortCode(String shortCode) {
        return repository.findByShortCode(shortCode);
    }

    /**
     * Update the original URL for an existing short code.
     */
    @Transactional
    public Optional<UrlMapping> updateUrl(String shortCode, String newUrl) {
        return repository.findByShortCode(shortCode).map(mapping -> {
            mapping.setOriginalUrl(newUrl);
            mapping.setUpdatedAt(LocalDateTime.now());
            return mapping;
        });
    }

    /**
     * Delete mapping by short code.
     */
    public boolean deleteUrl(String shortCode) {
        return repository.findByShortCode(shortCode).map(mapping -> {
            repository.delete(mapping);
            return true;
        }).orElse(false);
    }

    /**
     * Increment access count when short URL is used.
     */
    @Transactional
    public Optional<UrlMapping> incrementAccessCount(String shortCode) {
        return repository.findByShortCode(shortCode).map(mapping -> {
            mapping.setAccessCount(mapping.getAccessCount() + 1);
            mapping.setUpdatedAt(LocalDateTime.now());
            return mapping;
        });
    }
}
