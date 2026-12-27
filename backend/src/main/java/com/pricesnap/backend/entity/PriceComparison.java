package com.pricesnap.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "price_comparisons")
public class PriceComparison {

    @Id
    private UUID id;

    @Column(name = "scan_session_id", nullable = false)
    private UUID scanSessionId;

    @Column(name = "offline_effective_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal offlineEffectivePrice;

    @Column(name = "best_online_price", precision = 14, scale = 2)
    private BigDecimal bestOnlinePrice;

    @Column(name = "price_diff_amount", precision = 14, scale = 2)
    private BigDecimal priceDiffAmount;

    @Column(name = "price_diff_percent", precision = 6, scale = 2)
    private BigDecimal priceDiffPercent;

    @Column(nullable = false, length = 32)
    private String verdict;

    @Column(name = "verdict_reason")
    private String verdictReason;

    @Column(name = "compared_at", nullable = false)
    private Instant comparedAt;

    protected PriceComparison() {}

    public PriceComparison(
        UUID id,
        UUID scanSessionId,
        BigDecimal offlineEffectivePrice,
        BigDecimal bestOnlinePrice,
        BigDecimal priceDiffAmount,
        BigDecimal priceDiffPercent,
        String verdict,
        String verdictReason,
        Instant comparedAt
    ) {
        this.id = id;
        this.scanSessionId = scanSessionId;
        this.offlineEffectivePrice = offlineEffectivePrice;
        this.bestOnlinePrice = bestOnlinePrice;
        this.priceDiffAmount = priceDiffAmount;
        this.priceDiffPercent = priceDiffPercent;
        this.verdict = verdict;
        this.verdictReason = verdictReason;
        this.comparedAt = comparedAt;
    }

    public UUID getId() { return id; }
}
