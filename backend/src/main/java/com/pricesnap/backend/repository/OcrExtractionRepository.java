package com.pricesnap.backend.repository;

import com.pricesnap.backend.entity.OcrExtraction;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OcrExtractionRepository extends JpaRepository<OcrExtraction, UUID> {
    Optional<OcrExtraction> findByScanSessionId(UUID scanSessionId);
}
