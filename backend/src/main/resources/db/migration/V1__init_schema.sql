CREATE TABLE products (
    id UUID PRIMARY KEY,
    brand VARCHAR(120) NOT NULL,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100),
    official_url TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE product_variants (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    sku VARCHAR(120),
    barcode_gtin VARCHAR(64),
    model_code VARCHAR(120),
    size_label VARCHAR(50),
    color_label VARCHAR(80),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE scan_sessions (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    image_storage_key TEXT NOT NULL,
    image_mime_type VARCHAR(64) NOT NULL,
    image_size_bytes BIGINT NOT NULL,
    offline_currency VARCHAR(8) NOT NULL DEFAULT 'IDR',
    offline_list_price NUMERIC(14, 2),
    offline_sale_price NUMERIC(14, 2),
    store_name VARCHAR(150),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ocr_extractions (
    id UUID PRIMARY KEY,
    scan_session_id UUID NOT NULL UNIQUE REFERENCES scan_sessions(id) ON DELETE CASCADE,
    provider VARCHAR(64) NOT NULL,
    raw_text TEXT,
    detected_brand VARCHAR(120),
    detected_name VARCHAR(255),
    detected_sku VARCHAR(120),
    detected_list_price NUMERIC(14, 2),
    detected_sale_price NUMERIC(14, 2),
    confidence_score NUMERIC(4, 3),
    confirmed_by_user BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE marketplace_sources (
    id UUID PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    display_name VARCHAR(120) NOT NULL,
    source_type VARCHAR(32) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE price_comparisons (
    id UUID PRIMARY KEY,
    scan_session_id UUID NOT NULL REFERENCES scan_sessions(id) ON DELETE CASCADE,
    product_id UUID REFERENCES products(id) ON DELETE SET NULL,
    variant_id UUID REFERENCES product_variants(id) ON DELETE SET NULL,
    offline_effective_price NUMERIC(14, 2) NOT NULL,
    best_online_price NUMERIC(14, 2),
    price_diff_amount NUMERIC(14, 2),
    price_diff_percent NUMERIC(6, 2),
    verdict VARCHAR(32) NOT NULL,
    verdict_reason TEXT,
    compared_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE price_snapshots (
    id UUID PRIMARY KEY,
    comparison_id UUID NOT NULL REFERENCES price_comparisons(id) ON DELETE CASCADE,
    source_id UUID NOT NULL REFERENCES marketplace_sources(id),
    variant_id UUID REFERENCES product_variants(id) ON DELETE SET NULL,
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

CREATE INDEX idx_product_variants_sku ON product_variants(sku);
CREATE INDEX idx_product_variants_barcode ON product_variants(barcode_gtin);
CREATE INDEX idx_price_snapshots_variant_fetched ON price_snapshots(variant_id, fetched_at DESC);
CREATE INDEX idx_scan_sessions_created_at ON scan_sessions(created_at DESC);
