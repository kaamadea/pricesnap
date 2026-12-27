# System Architecture — PriceSnap

## 1. Gambaran Arsitektur
PriceSnap menggunakan monorepo dengan pemisahan jelas antara antarmuka mobile-first, API orkestrasi, dan modul integrasi eksternal:

    [Mobile Browser / PWA (Next.js + TS)]
                  |
                  | HTTPS / REST JSON + multipart/form-data
                  v
    [Spring Boot Backend (Java 21)]
       |-- Scan & OCR Orchestrator
       |-- Product Matching Engine
       |-- Price Comparison & Verdict Service
       |-- Marketplace Adapter Registry (Shopee, Tokopedia, TikTok Shop, Lazada, Blibli, Official Web)
                  |
         +--------+--------+
         |                 |
         v                 v
    [PostgreSQL 17]   [External Providers]
                      - Vision OCR / AI API
                      - Search / Affiliate / Official APIs

## 2. Keputusan Arsitektur Utama
1. **Modular Marketplace Adapters:** Setiap kanal harga diimplementasikan di balik interface adapter terpisah. Perubahan skema atau ketersediaan API satu marketplace tidak memengaruhi *core domain*.
2. **Human-in-the-Loop OCR Confirmation:** Hasil OCR ditampilkan ke pengguna untuk diverifikasi/diedit sebelum memicu pencarian mahal, menekan *false match*.
3. **Explicit Match Confidence & Verdict:** Perbandingan harga selalu membawa skor kecocokan (`matchScore`) dan catatan syarat harga (misalnya harga normal vs promo/voucher).
4. **Stateless API + Persistent Audit:** Backend menyimpan sesi scan, hasil ekstraksi, kandidat produk, dan snapshot harga untuk audit serta persiapan *price history* V2.

## 3. Alur Data End-to-End
1. Frontend mengirim gambar ke `POST /api/v1/scans`.
2. Backend menyimpan metadata scan (`PENDING`), memanggil layanan OCR/Vision, lalu memperbarui status ke `NEEDS_CONFIRMATION` (atau `FAILED`).
3. Pengguna mengonfirmasi/mengoreksi brand, nama, SKU, dan harga offline lalu memanggil `POST /api/v1/scans/{scanId}/compare`.
4. Backend menjalankan adapter pencarian paralel (dengan batas waktu), menghitung `matchScore`, menentukan *verdict*, menyimpan snapshot harga, dan mengembalikan `ComparisonResult`.

## 4. Deployment & Environment
- **Lokal:** Docker Compose (PostgreSQL 17), Spring Boot (`:8080`), Next.js (`:3000`).
- **Target Produksi:** Frontend di Vercel; Backend + PostgreSQL di cloud container/VM dengan variabel rahasia terenkripsi.
