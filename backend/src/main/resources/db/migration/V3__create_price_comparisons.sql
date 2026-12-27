CREATE TABLE IF NOT EXISTS price_comparisons (
    id UUID PRIMARY KEY,
    scan_session_id UUID NOT NULL REFERENCES scan_sessions(id) ON DELETE CASCADE,
    product_id UUID,
    variant_id UUID,
    offline_effective_price NUMERIC(14, 2) NOT NULL,
    best_online_price NUMERIC(14, 2),
    price_diff_amount NUMERIC(14, 2),
    price_diff_percent NUMERIC(6, 2),
    verdict VARCHAR(32) NOT NULL,
    verdict_reason TEXT,
    compared_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS price_snapshots (
    id UUID PRIMARY KEY,
    comparison_id UUID NOT NULL REFERENCES price_comparisons(id) ON DELETE CASCADE,
    source_id UUID NOT NULL REFERENCES marketplace_sources(id),
    variant_id UUID,
    external_listing_id VARCHAR(150),
    listing_title VARCHAR(300) NOT NULL,
    listing_url TEXT NOT NULL,
    seller_name VARCHAR(150),
    is_official_store BOOLEAN NOT NULL DEFAULT FALSE,
    price_amount NUMERIC(14, 2) NOT NULL,
    currency VARCHAR(8) NOT NULL DEFAULT 'IDR',
    price_condition VARCHAR(32) NOT NULL DEFAULT 'REGULAR',
    match_score NUMERIC(4, 3),
    fetched_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_price_comparisons_scan_session ON price_comparisons(scan_session_id, compared_at DESC);
CREATE INDEX IF NOT EXISTS idx_price_snapshots_comparison ON price_snapshots(comparison_id);
