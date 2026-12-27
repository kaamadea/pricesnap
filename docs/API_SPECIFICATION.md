# API Specification — PriceSnap Backend (v1)

Base URL lokal: `http://localhost:8080`

Format standar error:

~~~json
{
  "timestamp": "2026-12-27T12:00:00Z",
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "Deskripsi error yang aman dibaca klien",
  "requestId": "req_01J..."
}
~~~

## 1. Health Check
- `GET /api/health` — Status layanan backend (`UP`).
- `GET /actuator/health` — Status komponen termasuk koneksi PostgreSQL.

## 2. Upload & OCR Scan
### `POST /api/v1/scans`
- **Content-Type:** `multipart/form-data`
- **Field:** `image` (file JPEG/PNG/WEBP, maks 10 MB), `storeName` (opsional).
- **Response `201 Created`:**

~~~json
{
  "scanId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "NEEDS_CONFIRMATION",
  "ocr": {
    "detectedBrand": "Skechers",
    "detectedName": "Go Walk Joy",
    "detectedSku": "124085-BKW",
    "detectedListPrice": 1299000,
    "detectedSalePrice": 899000,
    "confidenceScore": 0.91
  }
}
~~~

### `GET /api/v1/scans/{scanId}`
- Mengambil detail sesi scan, hasil OCR, dan perbandingan terakhir (jika ada).
- **Response:** `200 OK` | `404 Not Found`.

## 3. Konfirmasi & Bandingkan Harga
### `POST /api/v1/scans/{scanId}/compare`
- **Content-Type:** `application/json`
- **Request Body:**

~~~json
{
  "brand": "Skechers",
  "productName": "Go Walk Joy",
  "sku": "124085-BKW",
  "barcode": null,
  "size": "42",
  "color": "BKW",
  "offlinePrice": 899000,
  "currency": "IDR",
  "prioritizeOfficialStore": true
}
~~~

- **Response `200 OK`:**

~~~json
{
  "comparisonId": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
  "scanId": "550e8400-e29b-41d4-a716-446655440000",
  "offlineEffectivePrice": 899000,
  "bestOnlinePrice": 749000,
  "priceDiffAmount": 150000,
  "priceDiffPercent": 16.69,
  "verdict": "ONLINE_CHEAPER",
  "verdictReason": "Official store online lebih murah 16.69% dengan SKU cocok.",
  "comparedAt": "2026-12-27T12:05:00Z",
  "offers": [
    {
      "sourceCode": "SHOPEE",
      "sourceName": "Shopee Indonesia",
      "sellerName": "Skechers Official Shop",
      "isOfficialStore": true,
      "title": "Skechers Go Walk Joy 124085-BKW",
      "price": 749000,
      "currency": "IDR",
      "priceCondition": "SALE",
      "matchScore": 0.96,
      "url": "https://example.invalid/listing"
    }
  ]
}
~~~

## 4. Sumber Marketplace (Metadata)
### `GET /api/v1/sources`
- Mengembalikan daftar kanal marketplace yang aktif di konfigurasi adapter.
- **Response:** `200 OK` (array objek `{ code, displayName, sourceType, active }`).
