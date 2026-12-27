package com.pricesnap.backend.repository;

import com.pricesnap.backend.entity.MarketplaceSource;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarketplaceSourceRepository extends JpaRepository<MarketplaceSource, UUID> {
    List<MarketplaceSource> findByActiveTrueOrderByDisplayNameAsc();
}
