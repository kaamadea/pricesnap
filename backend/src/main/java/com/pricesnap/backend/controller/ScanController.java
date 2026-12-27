package com.pricesnap.backend.controller;

import com.pricesnap.backend.service.ScanComparisonService;
import com.pricesnap.backend.service.ScanComparisonService.CompareRequest;
import com.pricesnap.backend.service.ScanComparisonService.CompareResponse;
import com.pricesnap.backend.service.ScanComparisonService.ScanResponse;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/scans")
@CrossOrigin(origins = "http://localhost:3000")
public class ScanController {

    private final ScanComparisonService service;

    public ScanController(ScanComparisonService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ScanResponse createScan(
        @RequestPart("image") MultipartFile image,
        @RequestParam(value = "storeName", required = false) String storeName
    ) {
        return service.createScan(image, storeName);
    }

    @GetMapping("/{scanId}")
    public ScanResponse getScan(@PathVariable UUID scanId) {
        return service.getScan(scanId);
    }

    @PostMapping("/{scanId}/compare")
    public CompareResponse compare(
        @PathVariable UUID scanId,
        @RequestBody CompareRequest request
    ) {
        return service.compareScan(scanId, request);
    }
}
