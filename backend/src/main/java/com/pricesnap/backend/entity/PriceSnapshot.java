package com.pricesnap.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "price_snapshots")
public class PriceSnapshot {

    @Id
    private UUID id;

    @Column(name = "comparison_id", nullable = false)
    private UUID comparisonId;

    @Column(name = "source_id", nullable = false)
    private UUID sourceId;

    @Column(name = "external_listing_id", length = 150)
    private String externalListingId;

    @Column(name = "listing_title", nullable = false, length = 300)
    private String listingTitle;

    @Column(name = "listing_url", nullable = false)
    private String listingUrl;

    @Column(name = "seller_name", length = 150)
    private String sellerName;

    @Column(name = "is_official_store", nullable = false)
    private boolean officialStore;

    @Column(name = "price_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal priceAmount;

    @Column(nullable = false, length = 8)
    private String currency;

    @Column(name = "price_condition", nullable = false, length = 32)
    private String priceCondition;

    @Column(name = "match_score", precision = 4, scale = 3)
    private BigDecimal matchScore;

    @Column(name = "fetched_at", nullable = false)
    private Instant fetchedAt;

    protected PriceSnapshot() {}

    public PriceSnapshot(
        UUID id,
        UUID comparisonId,
        UUID sourceId,
        String externalListingId,
        String listingTitle,
        String listingUrl,
        String sellerName,
        boolean officialStore,
        BigDecimal priceAmount,
        String currency,
        String priceCondition,
        BigDecimal matchScore,
        Instant fetchedAt
    ) {
        this.id = id;
        this.comparisonId = comparisonId;
        this.sourceId = sourceId;
        this.externalListingId = externalListingId;
        this.listingTitle = listingTitle;
        this.listingUrl = listingUrl;
        this.sellerName = sellerName;
        this.officialStore = officialStore;
        this.priceAmount = priceAmount;
        this.currency = currency;
        this.priceCondition = priceCondition;
        this.matchScore = matchScore;
        this.fetchedAt = fetchedAt;
    }
}
