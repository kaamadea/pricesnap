package com.pricesnap.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ocr_extractions")
public class OcrExtraction {

    @Id
    private UUID id;

    @Column(name = "scan_session_id", nullable = false, unique = true)
    private UUID scanSessionId;

    @Column(nullable = false, length = 64)
    private String provider;

    @Column(name = "raw_text")
    private String rawText;

    @Column(name = "detected_brand", length = 120)
    private String detectedBrand;

    @Column(name = "detected_name", length = 255)
    private String detectedName;

    @Column(name = "detected_sku", length = 120)
    private String detectedSku;

    @Column(name = "detected_list_price", precision = 14, scale = 2)
    private BigDecimal detectedListPrice;

    @Column(name = "detected_sale_price", precision = 14, scale = 2)
    private BigDecimal detectedSalePrice;

    @Column(name = "confidence_score", precision = 4, scale = 3)
    private BigDecimal confidenceScore;

    @Column(name = "confirmed_by_user", nullable = false)
    private boolean confirmedByUser;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected OcrExtraction() {}

    public OcrExtraction(
        UUID id,
        UUID scanSessionId,
        String provider,
        String rawText,
        String detectedBrand,
        String detectedName,
        String detectedSku,
        BigDecimal detectedListPrice,
        BigDecimal detectedSalePrice,
        BigDecimal confidenceScore
    ) {
        this.id = id;
        this.scanSessionId = scanSessionId;
        this.provider = provider;
        this.rawText = rawText;
        this.detectedBrand = detectedBrand;
        this.detectedName = detectedName;
        this.detectedSku = detectedSku;
        this.detectedListPrice = detectedListPrice;
        this.detectedSalePrice = detectedSalePrice;
        this.confidenceScore = confidenceScore;
        this.confirmedByUser = false;
        this.createdAt = Instant.now();
    }

    public void confirm() {
        this.confirmedByUser = true;
    }

    public UUID getId() { return id; }
    public UUID getScanSessionId() { return scanSessionId; }
    public String getProvider() { return provider; }
    public String getRawText() { return rawText; }
    public String getDetectedBrand() { return detectedBrand; }
    public String getDetectedName() { return detectedName; }
    public String getDetectedSku() { return detectedSku; }
    public BigDecimal getDetectedListPrice() { return detectedListPrice; }
    public BigDecimal getDetectedSalePrice() { return detectedSalePrice; }
    public BigDecimal getConfidenceScore() { return confidenceScore; }
    public boolean isConfirmedByUser() { return confirmedByUser; }
    public Instant getCreatedAt() { return createdAt; }
}
