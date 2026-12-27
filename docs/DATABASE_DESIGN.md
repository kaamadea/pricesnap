# Database Design (ERD & Schema) — PriceSnap

Database target: **PostgreSQL 17**.

## 1. Entity Relationship Diagram (Mermaid)

~~~mermaid
erDiagram
    PRODUCTS ||--o{ PRODUCT_VARIANTS : has
    SCAN_SESSIONS ||--o| OCR_EXTRACTIONS : produces
    SCAN_SESSIONS ||--o{ PRICE_COMPARISONS : generates
    PRODUCTS ||--o{ PRICE_COMPARISONS : matched_to
    PRODUCT_VARIANTS ||--o{ PRICE_COMPARISONS : matched_to
    MARKETPLACE_SOURCES ||--o{ PRICE_SNAPSHOTS : provides
    PRODUCT_VARIANTS ||--o{ PRICE_SNAPSHOTS : priced_in
    PRICE_COMPARISONS ||--o{ PRICE_SNAPSHOTS : references

    PRODUCTS {
        uuid id PK
        string brand
        string name
        string category
        string official_url
        timestamptz created_at
        timestamptz updated_at
    }

    PRODUCT_VARIANTS {
        uuid id PK
        uuid product_id FK
        string sku
        string barcode_gtin
        string model_code
        string size_label
        string color_label
        timestamptz created_at
    }

    SCAN_SESSIONS {
        uuid id PK
        string status
        string image_storage_key
        string image_mime_type
        bigint image_size_bytes
        string offline_currency
        numeric offline_list_price
        numeric offline_sale_price
        string store_name
        timestamptz created_at
        timestamptz updated_at
    }

    OCR_EXTRACTIONS {
        uuid id PK
        uuid scan_session_id FK
        string provider
        text raw_text
        string detected_brand
        string detected_name
        string detected_sku
        numeric detected_list_price
        numeric detected_sale_price
        numeric confidence_score
        boolean confirmed_by_user
        timestamptz created_at
    }

    MARKETPLACE_SOURCES {
        uuid id PK
        string code UK
        string display_name
        string source_type
        boolean is_active
        timestamptz created_at
    }

    PRICE_COMPARISONS {
        uuid id PK
        uuid scan_session_id FK
        uuid product_id FK
        uuid variant_id FK
        numeric offline_effective_price
        numeric best_online_price
        numeric price_diff_amount
        numeric price_diff_percent
        string verdict
        string verdict_reason
        timestamptz compared_at
    }

    PRICE_SNAPSHOTS {
        uuid id PK
        uuid comparison_id FK
        uuid source_id FK
        uuid variant_id FK
        string external_listing_id
        string listing_title
        string listing_url
        string seller_name
        boolean is_official_store
        numeric price_amount
        string currency
        string price_condition
        numeric match_score
        timestamptz fetched_at
    }
~~~

## 2. Catatan Enum & Indeks
- `scan_sessions.status`: `PENDING`, `NEEDS_CONFIRMATION`, `COMPARING`, `COMPLETED`, `FAILED`.
- `marketplace_sources.source_type`: `OFFICIAL_API`, `AFFILIATE_FEED`, `SEARCH_API`, `OFFICIAL_WEB`.
- `price_comparisons.verdict`: `OFFLINE_CHEAPER`, `ONLINE_CHEAPER`, `SIMILAR_PRICE`, `INSUFFICIENT_DATA`.
- `price_snapshots.price_condition`: `REGULAR`, `SALE`, `VOUCHER_ESTIMATED`, `MEMBER_ONLY`.
- Indeks yang direkomendasikan: `(product_variants.sku)`, `(product_variants.barcode_gtin)`, `(price_snapshots.variant_id, fetched_at DESC)`, `(scan_sessions.created_at DESC)`.
