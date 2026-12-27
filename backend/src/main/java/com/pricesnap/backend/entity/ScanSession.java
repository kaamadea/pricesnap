package com.pricesnap.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "scan_sessions")
public class ScanSession {

    @Id
    private UUID id;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "image_storage_key", nullable = false)
    private String imageStorageKey;

    @Column(name = "image_mime_type", nullable = false, length = 64)
    private String imageMimeType;

    @Column(name = "image_size_bytes", nullable = false)
    private long imageSizeBytes;

    @Column(name = "offline_currency", nullable = false, length = 8)
    private String offlineCurrency = "IDR";

    @Column(name = "offline_list_price", precision = 14, scale = 2)
    private BigDecimal offlineListPrice;

    @Column(name = "offline_sale_price", precision = 14, scale = 2)
    private BigDecimal offlineSalePrice;

    @Column(name = "store_name", length = 150)
    private String storeName;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ScanSession() {}

    public ScanSession(
        UUID id,
        String status,
        String imageStorageKey,
        String imageMimeType,
        long imageSizeBytes,
        String storeName
    ) {
        this.id = id;
        this.status = status;
        this.imageStorageKey = imageStorageKey;
        this.imageMimeType = imageMimeType;
        this.imageSizeBytes = imageSizeBytes;
        this.storeName = storeName;
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void markNeedsConfirmation(BigDecimal listPrice, BigDecimal salePrice) {
        this.status = "NEEDS_CONFIRMATION";
        this.offlineListPrice = listPrice;
        this.offlineSalePrice = salePrice;
        this.updatedAt = Instant.now();
    }

    public void markCompleted(BigDecimal effectivePrice) {
        this.status = "COMPLETED";
        this.offlineSalePrice = effectivePrice;
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getStatus() { return status; }
    public String getImageStorageKey() { return imageStorageKey; }
    public String getImageMimeType() { return imageMimeType; }
    public long getImageSizeBytes() { return imageSizeBytes; }
    public String getOfflineCurrency() { return offlineCurrency; }
    public BigDecimal getOfflineListPrice() { return offlineListPrice; }
    public BigDecimal getOfflineSalePrice() { return offlineSalePrice; }
    public String getStoreName() { return storeName; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
