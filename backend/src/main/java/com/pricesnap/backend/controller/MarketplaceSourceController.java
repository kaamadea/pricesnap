package com.pricesnap.backend.controller;

import com.pricesnap.backend.repository.MarketplaceSourceRepository;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sources")
@CrossOrigin(origins = "http://localhost:3000")
public class MarketplaceSourceController {

    private final MarketplaceSourceRepository repository;

    public MarketplaceSourceController(MarketplaceSourceRepository repository) {
        this.repository = repository;
    }

    public record SourceDto(String code, String displayName, String sourceType, boolean active) {}

    @GetMapping
    public List<SourceDto> listActiveSources() {
        return repository.findByActiveTrueOrderByDisplayNameAsc()
            .stream()
            .map(s -> new SourceDto(s.getCode(), s.getDisplayName(), s.getSourceType(), s.isActive()))
            .toList();
    }
}
