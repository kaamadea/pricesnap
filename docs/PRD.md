# Product Requirements Document (PRD) — PriceSnap

- **Versi:** v0.1 (MVP Draft)
- **Tagline:** Scan it. Compare it. Shop smarter.
- **Arah Produk:** Future Commercial Product (dimulai dari MVP mobile-first PWA)
- **Target Pasar:** Indonesia

## 1. Ringkasan Produk
PriceSnap adalah aplikasi web (PWA) pembanding harga yang membantu pembeli membandingkan harga label produk di toko offline (misalnya di mall) dengan harga produk identik di marketplace dan toko resmi Indonesia.

## 2. Masalah & Solusi
- **Masalah:** Label diskon di toko offline sering kali tidak lebih murah dibanding promo/voucher online, sementara pengecekan manual lintas aplikasi memakan waktu.
- **Solusi:** Alur singkat `HOME -> SCAN -> IDENTIFY PRODUCT -> COMPARE PRICE -> RESULT` dengan kombinasi OCR, pengenalan produk, pencocokan varian/SKU, dan kalkulasi selisih harga.

## 3. Target Pengguna
- Pembeli di mall/toko fisik yang ingin memverifikasi diskon sebelum checkout.
- *Price-conscious shoppers* dan *deal hunters* di Indonesia.

## 4. Functional Requirements (MVP)
- **FR-01 Upload Image:** Ambil foto langsung via kamera HP atau unggah gambar label harga/produk.
- **FR-02 OCR Extraction:** Ekstrak brand, nama produk, SKU/model, harga normal, dan harga diskon.
- **FR-03 Product Identification:** Identifikasi kandidat produk dari teks OCR, foto, atau barcode (opsional/lanjutan).
- **FR-04 Online Product Search:** Cari produk terkait dari adapter marketplace/sumber harga yang tersedia.
- **FR-05 Product Matching:** Evaluasi kecocokan brand, model/SKU, ukuran, warna, dan generasi produk.
- **FR-06 Price Comparison:** Bandingkan harga offline (prioritas harga diskon aktif, fallback harga normal) terhadap harga online.
- **FR-07 Price Verdict:** Hasilkan salah satu status: `OFFLINE_CHEAPER`, `ONLINE_CHEAPER`, `SIMILAR_PRICE`, atau `INSUFFICIENT_DATA`.
- **FR-08 Price Breakdown:** Tampilkan harga offline, daftar kandidat online, sumber/marketplace, status official store, selisih nominal & persentase, serta waktu pengecekan.

## 5. Non-Functional Requirements
- **Mobile-first & PWA:** Responsif di layar HP dan dapat di-install ke home screen.
- **Keamanan Upload:** Validasi tipe MIME, batas ukuran file, dan penghapusan/retensi gambar yang terkontrol.
- **Resiliensi Integrasi:** Timeout, retry terbatas, dan degradasi halus (`INSUFFICIENT_DATA`) jika sumber eksternal gagal.
- **Maintainability & QA:** Arsitektur modular per adapter marketplace, kontrak API terdokumentasi, unit/integration test, serta E2E test dengan Playwright.

## 6. Scope MVP vs. Fase Berikutnya
- **Termasuk MVP:** Upload foto, OCR, konfirmasi/koreksi hasil ekstraksi, pencarian & pencocokan dasar, perbandingan harga, *price verdict*.
- **Ditunda (V2/V3):** Akun pengguna & login, riwayat harga jangka panjang (*price history*), barcode scanner penuh, notifikasi turun harga, rekomendasi waktu beli.

## 7. Metrik Keberhasilan (Success Criteria)
- Pengguna dapat mengunggah label harga dan mengoreksi field OCR sebelum pencarian.
- Sistem mengembalikan perbandingan harga beserta *verdict* dan *timestamp* pengecekan.
- *Error rate* upload/API yang jelas dan dapat ditelusuri lewat `requestId`.
