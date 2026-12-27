package com.pricesnap.backend.service;

import com.pricesnap.backend.entity.MarketplaceSource;
import com.pricesnap.backend.entity.OcrExtraction;
import com.pricesnap.backend.entity.PriceComparison;
import com.pricesnap.backend.entity.PriceSnapshot;
import com.pricesnap.backend.entity.ScanSession;
import com.pricesnap.backend.repository.MarketplaceSourceRepository;
import com.pricesnap.backend.repository.OcrExtractionRepository;
import com.pricesnap.backend.repository.PriceComparisonRepository;
import com.pricesnap.backend.repository.PriceSnapshotRepository;
import com.pricesnap.backend.repository.ScanSessionRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ScanComparisonService {

    private static final List<String> ALLOWED_MIME = List.of("image/jpeg", "image/png", "image/webp");

    private final ScanSessionRepository scanSessionRepository;
    private final OcrExtractionRepository ocrExtractionRepository;
    private final MarketplaceSourceRepository sourceRepository;
    private final PriceComparisonRepository comparisonRepository;
    private final PriceSnapshotRepository snapshotRepository;
    private final Path uploadDir;

    public ScanComparisonService(
        ScanSessionRepository scanSessionRepository,
        OcrExtractionRepository ocrExtractionRepository,
        MarketplaceSourceRepository sourceRepository,
        PriceComparisonRepository comparisonRepository,
        PriceSnapshotRepository snapshotRepository,
        @Value("${pricesnap.upload-dir}") String uploadDir
    ) {
        this.scanSessionRepository = scanSessionRepository;
        this.ocrExtractionRepository = ocrExtractionRepository;
        this.sourceRepository = sourceRepository;
        this.comparisonRepository = comparisonRepository;
        this.snapshotRepository = snapshotRepository;
        this.uploadDir = Path.of(uploadDir);
    }

    public record OcrDto(
        String detectedBrand,
        String detectedName,
        String detectedSku,
        BigDecimal detectedListPrice,
        BigDecimal detectedSalePrice,
        BigDecimal confidenceScore
    ) {}

    public record ScanResponse(UUID scanId, String status, OcrDto ocr) {}

    public record CompareRequest(
        String brand,
        String productName,
        String sku,
        String barcode,
        String size,
        String color,
        BigDecimal offlinePrice,
        String currency,
        Boolean prioritizeOfficialStore
    ) {}

    public record OfferDto(
        String sourceCode,
        String sourceName,
        String sellerName,
        boolean isOfficialStore,
        String title,
        BigDecimal price,
        String currency,
        String priceCondition,
        double matchScore,
        String url
    ) {}

    public record CompareResponse(
        UUID comparisonId,
        UUID scanId,
        String sessionStatus,
        BigDecimal offlineEffectivePrice,
        BigDecimal bestOnlinePrice,
        BigDecimal priceDiffAmount,
        BigDecimal priceDiffPercent,
        String verdict,
        String verdictReason,
        Instant comparedAt,
        List<OfferDto> offers
    ) {}

    @Transactional
    public ScanResponse createScan(MultipartFile image, String storeName) {
        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File gambar wajib diunggah.");
        }
        String mime = image.getContentType();
        if (mime == null || !ALLOWED_MIME.contains(mime.toLowerCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Format gambar harus JPEG, PNG, atau WEBP.");
        }

        UUID scanId = UUID.randomUUID();
        String storageKey = scanId + "-" + sanitizeFilename(image.getOriginalFilename());
        try {
            Files.createDirectories(uploadDir);
            Files.copy(image.getInputStream(), uploadDir.resolve(storageKey));
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Gagal menyimpan file gambar.");
        }

        ScanSession session = new ScanSession(scanId, "PENDING", storageKey, mime, image.getSize(), storeName);
        BigDecimal listPrice = BigDecimal.valueOf(1299000);
        BigDecimal salePrice = BigDecimal.valueOf(899000);
        session.markNeedsConfirmation(listPrice, salePrice);
        scanSessionRepository.save(session);

        OcrExtraction ocr = new OcrExtraction(
            UUID.randomUUID(),
            scanId,
            "STUB_VISION_OCR",
            "BRAND: Skechers | ITEM: Go Walk Joy | SKU: 124085-BKW | SALE: 899000",
            "Skechers",
            "Go Walk Joy",
            "124085-BKW",
            listPrice,
            salePrice,
            BigDecimal.valueOf(0.850)
        );
        ocrExtractionRepository.save(ocr);

        return new ScanResponse(scanId, session.getStatus(), toOcrDto(ocr));
    }

    @Transactional(readOnly = true)
    public ScanResponse getScan(UUID scanId) {
        ScanSession session = scanSessionRepository.findById(scanId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sesi scan tidak ditemukan."));
        OcrExtraction ocr = ocrExtractionRepository.findByScanSessionId(scanId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hasil OCR belum tersedia."));
        return new ScanResponse(scanId, session.getStatus(), toOcrDto(ocr));
    }

    @Transactional
    public CompareResponse compareScan(UUID scanId, CompareRequest req) {
        ScanSession session = scanSessionRepository.findById(scanId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sesi scan tidak ditemukan."));
        if (req.offlinePrice() == null || req.offlinePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Harga offline harus lebih besar dari 0.");
        }

        ocrExtractionRepository.findByScanSessionId(scanId).ifPresent(ocr -> {
            ocr.confirm();
            ocrExtractionRepository.save(ocr);
        });

        boolean prioritizeOfficial = req.prioritizeOfficialStore() == null || req.prioritizeOfficialStore();
        String brand = blankToDefault(req.brand(), "Brand");
        String name = blankToDefault(req.productName(), "Produk");
        String sku = req.sku() == null ? "" : req.sku().trim();
        String currency = blankToDefault(req.currency(), "IDR");

        List<MarketplaceSource> sources = sourceRepository.findByActiveTrueOrderByDisplayNameAsc();
        List<OfferDto> offers = sources.stream()
            .map(src -> buildStubOffer(src, brand, name, sku, req.offlinePrice(), currency))
            .filter(o -> !prioritizeOfficial || o.isOfficialStore() || o.matchScore() >= 0.80)
            .sorted(Comparator.comparing(OfferDto::price))
            .toList();

        session.markCompleted(req.offlinePrice());
        scanSessionRepository.save(session);

        UUID comparisonId = UUID.randomUUID();
        Instant comparedAt = Instant.now();

        BigDecimal bestOnline = offers.isEmpty() ? null : offers.get(0).price();
        BigDecimal diffAmount = null;
        BigDecimal diffPercent = null;
        String verdict;
        String reason;

        if (bestOnline == null) {
            verdict = "INSUFFICIENT_DATA";
            reason = "Belum ada penawaran online yang memenuhi kriteria pencocokan.";
        } else {
            diffAmount = req.offlinePrice().subtract(bestOnline);
            diffPercent = diffAmount
                .abs()
                .multiply(BigDecimal.valueOf(100))
                .divide(req.offlinePrice(), 2, RoundingMode.HALF_UP);
            BigDecimal threshold = req.offlinePrice().multiply(BigDecimal.valueOf(0.03));
            if (diffAmount.abs().compareTo(threshold) <= 0) {
                verdict = "SIMILAR_PRICE";
                reason = "Selisih harga offline dan online berada dalam rentang wajar (<= 3%).";
            } else if (bestOnline.compareTo(req.offlinePrice()) < 0) {
                verdict = "ONLINE_CHEAPER";
                reason = "Harga online terbaik lebih murah " + diffPercent + "% dibanding label offline.";
            } else {
                verdict = "OFFLINE_CHEAPER";
                reason = "Harga label offline lebih murah " + diffPercent + "% dibanding penawaran online.";
            }
        }

        PriceComparison comparison = new PriceComparison(
            comparisonId,
            scanId,
            req.offlinePrice(),
            bestOnline,
            diffAmount,
            diffPercent,
            verdict,
            reason,
            comparedAt
        );
        comparisonRepository.save(comparison);

        for (OfferDto offer : offers) {
            MarketplaceSource source = sources.stream()
                .filter(s -> s.getCode().equals(offer.sourceCode()))
                .findFirst()
                .orElse(null);
            if (source == null) continue;

            PriceSnapshot snapshot = new PriceSnapshot(
                UUID.randomUUID(),
                comparisonId,
                source.getId(),
                "stub-" + offer.sourceCode().toLowerCase(Locale.ROOT),
                offer.title(),
                offer.url(),
                offer.sellerName(),
                offer.isOfficialStore(),
                offer.price(),
                offer.currency(),
                offer.priceCondition(),
                BigDecimal.valueOf(offer.matchScore()),
                comparedAt
            );
            snapshotRepository.save(snapshot);
        }

        return new CompareResponse(
            comparisonId,
            scanId,
            session.getStatus(),
            req.offlinePrice(),
            bestOnline,
            diffAmount,
            diffPercent,
            verdict,
            reason,
            comparedAt,
            offers
        );
    }

    private OfferDto buildStubOffer(
        MarketplaceSource src,
        String brand,
        String name,
        String sku,
        BigDecimal offlinePrice,
        String currency
    ) {
        double factor = switch (src.getCode()) {
            case "SHOPEE" -> 0.86;
            case "TOKOPEDIA" -> 0.89;
            case "BLIBLI" -> 0.93;
            case "OFFICIAL_WEB" -> 0.98;
            case "LAZADA" -> 0.91;
            default -> 0.95;
        };
        BigDecimal price = offlinePrice.multiply(BigDecimal.valueOf(factor)).setScale(0, RoundingMode.HALF_UP);
        boolean official = "SHOPEE".equals(src.getCode())
            || "BLIBLI".equals(src.getCode())
            || "OFFICIAL_WEB".equals(src.getCode());
        double score = sku.isBlank() ? 0.82 : 0.94;
        String baseTitle = name.toLowerCase(Locale.ROOT).startsWith(brand.toLowerCase(Locale.ROOT))
            ? name
            : (brand + " " + name);
        String title = (baseTitle + (sku.isBlank() ? "" : " " + sku)).trim();
        return new OfferDto(
            src.getCode(),
            src.getDisplayName(),
            brand + " Official Store",
            official,
            title,
            price,
            currency,
            "SALE",
            score,
            "https://example.invalid/offers/" + src.getCode().toLowerCase(Locale.ROOT)
        );
    }

    private OcrDto toOcrDto(OcrExtraction ocr) {
        return new OcrDto(
            ocr.getDetectedBrand(),
            ocr.getDetectedName(),
            ocr.getDetectedSku(),
            ocr.getDetectedListPrice(),
            ocr.getDetectedSalePrice(),
            ocr.getConfidenceScore()
        );
    }

    private static String blankToDefault(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    private static String sanitizeFilename(String name) {
        if (name == null || name.isBlank()) return "upload.jpg";
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
